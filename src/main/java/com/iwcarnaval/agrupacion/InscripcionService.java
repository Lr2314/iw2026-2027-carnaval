package com.iwcarnaval.agrupacion;

import com.iwcarnaval.actuacion.ActuacionRepository;
import com.iwcarnaval.common.Email;
import com.iwcarnaval.common.NotFoundException;
import com.iwcarnaval.common.Notificador;
import com.iwcarnaval.edicion.BasesCoac2026;
import com.iwcarnaval.edicion.Edicion;
import com.iwcarnaval.edicion.EdicionRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Clock;
import java.time.LocalDate;
import java.util.HashSet;
import java.util.List;
import java.util.Optional;
import java.util.Set;
import java.util.UUID;
import java.util.stream.Collectors;

/**
 * Servicio de aplicación: ciclo de vida de la inscripción de una agrupación en una edición, con las
 * condiciones de las bases (fianza según modalidad, entidad, figuras, documentación y estados).
 *
 * <p>Las reglas que solo dependen de los datos de la inscripción las protege la entidad
 * {@link Inscripcion}; aquí va lo que necesita consultar la base de datos («una inscripción por edición»)
 * o las bases ({@link BasesCoac2026}).</p>
 */
@Service
@Transactional
public class InscripcionService {

    private final InscripcionRepository inscripciones;
    private final AgrupacionRepository agrupaciones;
    private final EdicionRepository ediciones;
    private final PersonaRepository personas;
    private final ActuacionRepository actuaciones;
    private final PasarelaPago pasarelaPago;
    private final Notificador notificador;
    private final BasesCoac2026 bases;
    private final Clock clock;

    public InscripcionService(InscripcionRepository inscripciones, AgrupacionRepository agrupaciones,
                              EdicionRepository ediciones, PersonaRepository personas,
                              ActuacionRepository actuaciones, PasarelaPago pasarelaPago,
                              Notificador notificador, BasesCoac2026 bases, Clock clock) {
        this.inscripciones = inscripciones;
        this.agrupaciones = agrupaciones;
        this.ediciones = ediciones;
        this.personas = personas;
        this.actuaciones = actuaciones;
        this.pasarelaPago = pasarelaPago;
        this.notificador = notificador;
        this.bases = bases;
        this.clock = clock;
    }

    /**
     * Abre la inscripción (en borrador) de una agrupación. La fianza se calcula sola según su modalidad:
     * 300 € para coros, chirigotas y comparsas y 150 € para cuartetos.
     *
     * @param agrupacionId agrupación que se inscribe
     * @param edicionId    edición del concurso
     * @return la inscripción creada
     * @throws InscripcionException si la agrupación ya estaba inscrita en esa edición
     */
    public InscripcionResumen inscribir(UUID agrupacionId, UUID edicionId) {
        Agrupacion agrupacion = agrupaciones.findById(agrupacionId)
                .orElseThrow(() -> new NotFoundException("la agrupación", agrupacionId));
        Edicion edicion = ediciones.findById(edicionId)
                .orElseThrow(() -> new NotFoundException("la edición", edicionId));
        if (inscripciones.existsByEdicionAndAgrupacion(edicion, agrupacion)) {
            throw InscripcionException.yaInscrita(agrupacion.getNombre(), edicion.getAnio());
        }
        Inscripcion inscripcion = new Inscripcion(edicion, agrupacion,
                bases.fianza(agrupacion.getModalidad()), LocalDate.now(clock));
        return InscripcionResumen.of(inscripciones.save(inscripcion));
    }

    /**
     * Cobra la fianza a través de la pasarela de pago y deja constancia del resguardo.
     *
     * @param inscripcionId inscripción que se paga
     * @return la inscripción con el resguardo de fianza recibido
     */
    public InscripcionResumen pagarFianza(UUID inscripcionId) {
        Inscripcion inscripcion = buscar(inscripcionId);
        inscripcion.registrarResguardoFianza();
        pasarelaPago.cobrarFianza(inscripcionId, inscripcion.getFianza());
        avisar(inscripcion, "Fianza recibida",
                "Se ha recibido la fianza de «" + inscripcion.getNombreEnEdicion() + "» en la edición "
                        + inscripcion.getEdicion().getAnio() + ".");
        return InscripcionResumen.of(inscripcion);
    }

    /**
     * Presenta la inscripción: si cumple todas las bases pasa a «inscrita».
     *
     * @param inscripcionId inscripción
     * @throws InscripcionException con la lista completa de incumplimientos si falta algo
     */
    public InscripcionResumen presentar(UUID inscripcionId) {
        Inscripcion inscripcion = buscar(inscripcionId);
        inscripcion.presentar(bases.reglas(inscripcion.getAgrupacion().getModalidad()));
        avisar(inscripcion, "Inscripción presentada",
                "La inscripción de «" + inscripcion.getNombreEnEdicion() + "» en la edición "
                        + inscripcion.getEdicion().getAnio() + " cumple las bases y queda inscrita.");
        return InscripcionResumen.of(inscripcion);
    }

    /**
     * La organización pide subsanar la inscripción: vuelve a ser editable.
     *
     * @param inscripcionId inscripción
     * @param motivo        qué hay que corregir
     */
    public void solicitarSubsanacion(UUID inscripcionId, String motivo) {
        Inscripcion inscripcion = buscar(inscripcionId);
        inscripcion.solicitarSubsanacion(motivo);
        avisar(inscripcion, "Subsanación pendiente", "Hay que corregir la inscripción: " + motivo);
    }

    /**
     * La agrupación comunica su baja del concurso.
     *
     * @param inscripcionId inscripción
     */
    public void comunicarBaja(UUID inscripcionId) {
        Inscripcion inscripcion = buscar(inscripcionId);
        inscripcion.comunicarBaja();
        avisar(inscripcion, "Baja comunicada",
                "«" + inscripcion.getNombreEnEdicion() + "» ha comunicado su baja de la edición "
                        + inscripcion.getEdicion().getAnio() + ".");
    }

    /** Guarda los datos de la entidad que presenta la agrupación. */
    public void actualizarEntidad(UUID inscripcionId, EntidadForm form) {
        buscar(inscripcionId).setEntidad(new EntidadPresentadora(form.getNombre(), form.getNif(),
                form.isEstatutosPresentados(), form.isCertificadoDigital()));
    }

    /** Guarda el estado de la documentación obligatoria. */
    public void actualizarDocumentacion(UUID inscripcionId, DocumentacionForm form) {
        Inscripcion inscripcion = buscar(inscripcionId);
        inscripcion.setDocumentacion(new DocumentacionInscripcion(form.isHojaInscripcionFirmada(),
                form.isBoletinInscripcion(), form.isResguardoFianza(),
                inscripcion.getDocumentacion().proyectoEscenografiaEntregado()));
    }

    /**
     * Registra la entrega del proyecto de escenografía. Debe hacerse al menos 30 días naturales antes de la
     * primera actuación de la agrupación.
     *
     * @param inscripcionId inscripción
     * @param entrega       día de la entrega
     * @throws InscripcionException si la entrega es posterior al límite
     */
    public void registrarProyecto(UUID inscripcionId, LocalDate entrega) {
        Inscripcion inscripcion = buscar(inscripcionId);
        inscripcion.registrarProyecto(entrega, primeraActuacion(inscripcion).orElse(null));
    }

    /** Guarda las figuras obligatorias y la autoría de letra y música. */
    public void actualizarFiguras(UUID inscripcionId, FigurasForm form) {
        Inscripcion inscripcion = buscar(inscripcionId);
        inscripcion.setRepresentanteLegal(persona(form.getRepresentanteLegalId()));
        inscripcion.setPortavoz(persona(form.getPortavozId()));
        inscripcion.setDireccionMusical(persona(form.getDireccionMusicalId()));
        inscripcion.setDireccionEscenica(persona(form.getDireccionEscenicaId()));
        inscripcion.setAutoresLetra(personas(form.getAutoresLetraIds()));
        inscripcion.setAutoresMusica(personas(form.getAutoresMusicaIds()));
    }

    /**
     * Concede un premio a la agrupación en la edición.
     *
     * @param inscripcionId inscripción
     * @param detalle       premio, p. ej. «1er Premio»
     */
    public void otorgarPremio(UUID inscripcionId, String detalle) {
        buscar(inscripcionId).otorgarPremio(detalle);
    }

    /** Retira el premio de la agrupación en la edición. */
    public void retirarPremio(UUID inscripcionId) {
        buscar(inscripcionId).retirarPremio();
    }

    /**
     * @param inscripcionId inscripción
     * @return todos los datos de la inscripción y la lista de comprobación de las bases
     */
    @Transactional(readOnly = true)
    public InscripcionDetalle detalle(UUID inscripcionId) {
        Inscripcion i = buscar(inscripcionId);
        var reglas = bases.reglas(i.getAgrupacion().getModalidad());
        Optional<LocalDate> primera = primeraActuacion(i);
        return new InscripcionDetalle(InscripcionResumen.of(i), reglas, i.getMotivoSubsanacion(), i.getEntidad(),
                i.getDocumentacion(), resumen(i.getRepresentanteLegal()), resumen(i.getPortavoz()),
                resumen(i.getDireccionMusical()), resumen(i.getDireccionEscenica()),
                i.getAutoresLetra().stream().map(PersonaResumen::of).collect(Collectors.toSet()),
                i.getAutoresMusica().stream().map(PersonaResumen::of).collect(Collectors.toSet()),
                i.getComponentes().stream().map(ComponenteResumen::of).toList(), i.problemas(reglas),
                primera.orElse(null), primera.map(Inscripcion::fechaLimiteProyecto).orElse(null), i.isEditable());
    }

    /** @return inscripciones de una edición, ordenadas por nombre */
    @Transactional(readOnly = true)
    public List<InscripcionResumen> deEdicion(UUID edicionId) {
        Edicion edicion = ediciones.findById(edicionId)
                .orElseThrow(() -> new NotFoundException("la edición", edicionId));
        return inscripciones.findByEdicionOrderByNombreEnEdicionAsc(edicion).stream()
                .map(InscripcionResumen::of).toList();
    }

    /** @return historial de inscripciones de una agrupación, de la más reciente a la más antigua */
    @Transactional(readOnly = true)
    public List<InscripcionResumen> deAgrupacion(UUID agrupacionId) {
        Agrupacion agrupacion = agrupaciones.findById(agrupacionId)
                .orElseThrow(() -> new NotFoundException("la agrupación", agrupacionId));
        return inscripciones.findByAgrupacionOrderByEdicionAnioDesc(agrupacion).stream()
                .map(InscripcionResumen::of).toList();
    }

    private Optional<LocalDate> primeraActuacion(Inscripcion inscripcion) {
        return actuaciones.findByInscripcion(inscripcion).stream()
                .map(a -> a.getJornada().getFecha()).min(LocalDate::compareTo);
    }

    private Persona persona(UUID id) {
        return id == null ? null : personas.findById(id).orElseThrow(() -> new NotFoundException("la persona", id));
    }

    private Set<Persona> personas(Set<UUID> ids) {
        Set<Persona> resultado = new HashSet<>();
        ids.forEach(id -> resultado.add(persona(id)));
        return resultado;
    }

    private static PersonaResumen resumen(Persona persona) {
        return persona == null ? null : PersonaResumen.of(persona);
    }

    private void avisar(Inscripcion inscripcion, String asunto, String mensaje) {
        var responsable = inscripcion.getAgrupacion().getResponsable();
        if (responsable != null) {
            Email email = responsable.getEmail();
            if (email != null) {
                notificador.enviar(email.valor(), asunto, mensaje);
            }
        }
    }

    private Inscripcion buscar(UUID id) {
        return inscripciones.findById(id).orElseThrow(() -> new NotFoundException("la inscripción", id));
    }
}
