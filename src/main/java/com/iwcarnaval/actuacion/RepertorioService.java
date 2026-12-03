package com.iwcarnaval.actuacion;

import com.iwcarnaval.agrupacion.Persona;
import com.iwcarnaval.agrupacion.PersonaRepository;
import com.iwcarnaval.common.NotFoundException;
import com.iwcarnaval.edicion.BasesCoac2026;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.UUID;

/**
 * Servicio de aplicación: repertorio (piezas, letras y autorías). Cubre la «catalogación del
 * archivo» y la consulta pública del repertorio.
 */
@Service
@Transactional
public class RepertorioService {

    private final PiezaMusicalRepository piezas;
    private final PersonaRepository personas;
    private final ActuacionRepository actuaciones;
    private final BasesCoac2026 bases;

    public RepertorioService(PiezaMusicalRepository piezas, PersonaRepository personas,
                             ActuacionRepository actuaciones, BasesCoac2026 bases) {
        this.piezas = piezas;
        this.personas = personas;
        this.actuaciones = actuaciones;
        this.bases = bases;
    }

    /**
     * Cataloga una pieza nueva. Si se indica autor se busca por nombre y apellidos o se crea.
     *
     * @param form datos de la pieza
     * @return la pieza creada
     */
    public PiezaResumen crear(PiezaForm form) {
        Persona autor = buscarOCrearAutor(form.getAutorNombre(), form.getAutorApellidos());
        PiezaMusical pieza = new PiezaMusical(form.getTitulo(), form.getTipo(), autor);
        pieza.setLetra(form.getLetra());
        pieza.setMusica(form.getMusica());
        pieza.setEstribillo(form.getEstribillo());
        if (form.isTienePremio()) {
            pieza.otorgarPremio(form.getDetallePremio());
        }
        return PiezaResumen.of(piezas.save(pieza), List.of());
    }

    /**
     * Asocia una pieza al repertorio de una actuación.
     *
     * @param actuacionId actuación
     * @param piezaId     pieza que se interpreta
     */
    public void asignarAActuacion(UUID actuacionId, UUID piezaId) {
        Actuacion actuacion = actuaciones.findById(actuacionId)
                .orElseThrow(() -> new NotFoundException("la actuación", actuacionId));
        PiezaMusical pieza = piezas.findById(piezaId)
                .orElseThrow(() -> new NotFoundException("la pieza", piezaId));
        var reglas = bases.reglas(actuacion.getInscripcion().getAgrupacion().getModalidad());
        if (!actuacion.admitePieza(pieza, reglas)) {
            int cupo = reglas.repertorio().stream().filter(r -> r.admitidos().contains(pieza.getTipo()))
                    .mapToInt(r -> r.cantidad()).sum();
            throw ActuacionException.piezasDeMas(pieza.getTipo().name().toLowerCase().replace('_', ' '), cupo);
        }
        actuacion.agregarPieza(pieza);
    }

    /**
     * Busca piezas por título o por autor; con texto vacío devuelve todo el repertorio.
     *
     * @param texto fragmento a buscar
     * @return piezas encontradas con el contexto de sus interpretaciones
     */
    @Transactional(readOnly = true)
    public List<PiezaResumen> buscar(String texto) {
        return buscar(texto, null, false);
    }

    /**
     * Busca piezas con filtros combinables.
     *
     * @param texto         fragmento del título o del autor, o {@code null}
     * @param tipo          tipo de pieza, o {@code null} para todos
     * @param soloPremiadas si es {@code true}, solo las piezas con premio
     * @return piezas encontradas, por título
     */
    @Transactional(readOnly = true)
    public List<PiezaResumen> buscar(String texto, TipoPieza tipo, boolean soloPremiadas) {
        List<PiezaMusical> encontradas = (texto == null || texto.isBlank())
                ? piezas.findAll().stream().sorted((a, b) -> a.getTitulo().compareToIgnoreCase(b.getTitulo())).toList()
                : piezas.buscar(texto.trim());
        return encontradas.stream()
                .filter(p -> tipo == null || p.getTipo() == tipo)
                .filter(p -> !soloPremiadas || p.isTienePremio())
                .map(p -> PiezaResumen.of(p, interpretacionesDe(p)))
                .toList();
    }

    /**
     * @param autorId autor
     * @return las piezas de ese autor
     */
    @Transactional(readOnly = true)
    public List<PiezaResumen> deAutor(java.util.UUID autorId) {
        return piezas.findByAutorIdOrderByTituloAsc(autorId).stream()
                .map(p -> PiezaResumen.of(p, interpretacionesDe(p))).toList();
    }

    /**
     * Concede o retira el premio de una pieza.
     *
     * @param piezaId pieza
     * @param detalle premio concedido, o {@code null} para retirarlo
     */
    public void premiar(UUID piezaId, String detalle) {
        PiezaMusical pieza = piezas.findById(piezaId).orElseThrow(() -> new NotFoundException("la pieza", piezaId));
        if (detalle == null || detalle.isBlank()) {
            pieza.retirarPremio();
        } else {
            pieza.otorgarPremio(detalle);
        }
    }

    private List<String> interpretacionesDe(PiezaMusical pieza) {
        return actuaciones.findByPiezasContaining(pieza).stream()
                .map(a -> a.getInscripcion().getNombreEnEdicion() + " (" + a.getEdicion().getAnio() + ")")
                .distinct()
                .toList();
    }

    private Persona buscarOCrearAutor(String nombre, String apellidos) {
        if (nombre == null || nombre.isBlank() || apellidos == null || apellidos.isBlank()) {
            return null;
        }
        return personas.findFirstByNombreIgnoreCaseAndApellidosIgnoreCase(nombre.trim(), apellidos.trim())
                .orElseGet(() -> personas.save(new Persona(nombre, apellidos)));
    }
}
