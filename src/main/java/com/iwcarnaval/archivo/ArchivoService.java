package com.iwcarnaval.archivo;

import com.iwcarnaval.actuacion.Actuacion;
import com.iwcarnaval.actuacion.ActuacionMapper;
import com.iwcarnaval.actuacion.ActuacionRepository;
import com.iwcarnaval.actuacion.ActuacionResumen;
import com.iwcarnaval.actuacion.PiezaMusical;
import com.iwcarnaval.actuacion.PiezaMusicalRepository;
import com.iwcarnaval.actuacion.RepertorioService;
import com.iwcarnaval.agrupacion.Agrupacion;
import com.iwcarnaval.agrupacion.AgrupacionRepository;
import com.iwcarnaval.agrupacion.AgrupacionResumen;
import com.iwcarnaval.agrupacion.ComponenteResumen;
import com.iwcarnaval.agrupacion.Inscripcion;
import com.iwcarnaval.agrupacion.InscripcionRepository;
import com.iwcarnaval.agrupacion.InscripcionResumen;
import com.iwcarnaval.agrupacion.Modalidad;
import com.iwcarnaval.agrupacion.Persona;
import com.iwcarnaval.common.NotFoundException;
import com.iwcarnaval.common.Nota;
import com.iwcarnaval.edicion.Edicion;
import com.iwcarnaval.edicion.EdicionRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.Comparator;
import java.util.EnumMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.stream.Collectors;

/**
 * Servicio de aplicación: consultas del portal público (agrupaciones, fichas, archivo, autores, premiados,
 * resultados y orden de actuación). Todo es de solo lectura, solo muestra inscripciones presentadas y
 * completas y no expone datos personales como el DNI.
 *
 * <p>Los filtros se aplican con <i>streams</i>: la consulta dice qué se quiere, no cómo recorrer la lista.</p>
 */
@Service
@Transactional(readOnly = true)
public class ArchivoService {

    private final EdicionRepository ediciones;
    private final InscripcionRepository inscripciones;
    private final AgrupacionRepository agrupaciones;
    private final ActuacionRepository actuaciones;
    private final PiezaMusicalRepository piezas;
    private final RepertorioService repertorio;
    private final ActuacionMapper mapper;

    public ArchivoService(EdicionRepository ediciones, InscripcionRepository inscripciones,
                          AgrupacionRepository agrupaciones, ActuacionRepository actuaciones,
                          PiezaMusicalRepository piezas, RepertorioService repertorio, ActuacionMapper mapper) {
        this.ediciones = ediciones;
        this.inscripciones = inscripciones;
        this.agrupaciones = agrupaciones;
        this.actuaciones = actuaciones;
        this.piezas = piezas;
        this.repertorio = repertorio;
        this.mapper = mapper;
    }

    /**
     * Participaciones del archivo histórico, filtradas por año, modalidad o parte del nombre. Los criterios
     * {@code null} (o texto vacío) no filtran.
     *
     * @return participaciones de la edición más reciente a la más antigua
     */
    public List<InscripcionResumen> buscarParticipaciones(Integer anio, Modalidad modalidad, String texto) {
        String fragmento = texto == null ? "" : texto.trim().toLowerCase();
        return inscripciones.findAll().stream()
                .filter(Inscripcion::isInscrita)
                .filter(i -> anio == null || i.getEdicion().getAnio() == anio)
                .filter(i -> modalidad == null || i.getAgrupacion().getModalidad() == modalidad)
                .filter(i -> i.getNombreEnEdicion().toLowerCase().contains(fragmento))
                .sorted(Comparator.comparingInt((Inscripcion i) -> i.getEdicion().getAnio()).reversed()
                        .thenComparing(Inscripcion::getNombreEnEdicion, String.CASE_INSENSITIVE_ORDER))
                .map(InscripcionResumen::of)
                .toList();
    }

    /**
     * Tarjetas de agrupaciones para las rejillas del portal, con filtros combinables.
     *
     * @param modalidad     modalidad, o {@code null} para todas
     * @param anio          año en que participó, o {@code null} para cualquiera
     * @param soloPremiadas si es {@code true}, solo las que tienen algún premio (en ese año, si se indica)
     * @param texto         fragmento del nombre, o {@code null}
     * @return tarjetas ordenadas por nombre
     */
    public List<TarjetaAgrupacion> agrupaciones(Modalidad modalidad, Integer anio, boolean soloPremiadas,
                                                String texto) {
        String fragmento = texto == null ? "" : texto.trim().toLowerCase();
        Map<Agrupacion, List<Inscripcion>> porAgrupacion = inscripciones.findAll().stream()
                .filter(Inscripcion::isInscrita)
                .collect(Collectors.groupingBy(Inscripcion::getAgrupacion));
        return porAgrupacion.entrySet().stream()
                .filter(e -> modalidad == null || e.getKey().getModalidad() == modalidad)
                .filter(e -> anio == null || e.getValue().stream().anyMatch(i -> i.getEdicion().getAnio() == anio))
                .filter(e -> !soloPremiadas || e.getValue().stream()
                        .anyMatch(i -> i.isTienePremio() && (anio == null || i.getEdicion().getAnio() == anio)))
                .filter(e -> e.getKey().getNombre().toLowerCase().contains(fragmento)
                        || e.getValue().stream().anyMatch(i -> i.getNombreEnEdicion().toLowerCase().contains(fragmento)))
                .map(e -> tarjeta(e.getKey(), e.getValue()))
                .sorted(Comparator.comparing(TarjetaAgrupacion::nombre, String.CASE_INSENSITIVE_ORDER))
                .toList();
    }

    /**
     * @param anio año de la edición
     * @return número de agrupaciones inscritas por modalidad (con las cuatro modalidades presentes)
     */
    public Map<Modalidad, Long> contarPorModalidad(int anio) {
        Map<Modalidad, Long> cuenta = new EnumMap<>(Modalidad.class);
        for (Modalidad m : Modalidad.values()) {
            cuenta.put(m, 0L);
        }
        inscripciones.findAll().stream()
                .filter(Inscripcion::isInscrita)
                .filter(i -> i.getEdicion().getAnio() == anio)
                .forEach(i -> cuenta.merge(i.getAgrupacion().getModalidad(), 1L, Long::sum));
        return cuenta;
    }

    /**
     * Ficha de una agrupación: sus datos y su historial de participaciones.
     *
     * @throws NotFoundException si no existe
     */
    public FichaAgrupacion ficha(UUID agrupacionId) {
        Agrupacion agrupacion = agrupaciones.findById(agrupacionId)
                .orElseThrow(() -> new NotFoundException("la agrupación", agrupacionId));
        List<FichaAgrupacion.Participacion> participaciones =
                inscripciones.findByAgrupacionOrderByEdicionAnioDesc(agrupacion).stream()
                        .filter(Inscripcion::isInscrita)
                        .map(this::participacion)
                        .toList();
        return new FichaAgrupacion(AgrupacionResumen.of(agrupacion), participaciones);
    }

    /**
     * Resultados de una edición: actuaciones ordenadas por puntuación total de mayor a menor; las que aún no
     * tienen notas van al final.
     */
    public List<ActuacionResumen> resultados(UUID edicionId) {
        return actuaciones.findByEdicion(edicion(edicionId)).stream()
                .map(mapper::resumen)
                .sorted(Comparator.comparing(ActuacionResumen::puntuacionTotal,
                        Comparator.nullsLast(Comparator.reverseOrder())))
                .toList();
    }

    /** Programa de actuaciones de una edición: fecha, fase y orden de salida. */
    public List<ActuacionResumen> programa(UUID edicionId) {
        return actuaciones.findByEdicion(edicion(edicionId)).stream().map(mapper::resumen).toList();
    }

    /** @return los autores de letras con piezas catalogadas, por apellidos */
    public List<AutorResumen> autores() {
        Map<Persona, List<PiezaMusical>> porAutor = piezas.findAll().stream()
                .filter(p -> p.getAutor() != null)
                .collect(Collectors.groupingBy(PiezaMusical::getAutor));
        return porAutor.entrySet().stream()
                .map(e -> autor(e.getKey(), e.getValue()))
                .sorted(Comparator.comparing(AutorResumen::nombreCompleto, String.CASE_INSENSITIVE_ORDER))
                .toList();
    }

    /**
     * @param autorId identificador de la persona autora
     * @return su ficha con las piezas catalogadas
     * @throws NotFoundException si no es autor de ninguna pieza
     */
    public AutorFicha fichaAutor(UUID autorId) {
        List<PiezaMusical> suyas = piezas.findByAutorIdOrderByTituloAsc(autorId);
        if (suyas.isEmpty()) {
            throw new NotFoundException("el autor", autorId);
        }
        return new AutorFicha(autor(suyas.get(0).getAutor(), suyas), repertorio.deAutor(autorId));
    }

    /** @return agrupaciones y piezas premiadas, de la edición más reciente a la más antigua */
    public Premiados premiados() {
        List<Premiados.PremioAgrupacion> premios = inscripciones.findAll().stream()
                .filter(Inscripcion::isTienePremio)
                .sorted(Comparator.comparingInt((Inscripcion i) -> i.getEdicion().getAnio()).reversed()
                        .thenComparing(Inscripcion::getNombreEnEdicion, String.CASE_INSENSITIVE_ORDER))
                .map(i -> new Premiados.PremioAgrupacion(i.getAgrupacion().getId(), i.getNombreEnEdicion(),
                        i.getAgrupacion().getModalidad(), i.getAgrupacion().getImagenUrl(),
                        i.getEdicion().getAnio(), i.getDetallePremio()))
                .toList();
        return new Premiados(premios, repertorio.buscar(null, null, true));
    }

    // ------------------------------------------------------------------ privados

    private TarjetaAgrupacion tarjeta(Agrupacion a, List<Inscripcion> suyas) {
        Inscripcion premio = suyas.stream().filter(Inscripcion::isTienePremio)
                .max(Comparator.comparingInt(i -> i.getEdicion().getAnio())).orElse(null);
        return new TarjetaAgrupacion(a.getId(), a.getNombre(), a.getModalidad(), a.getLocalidad(), a.getImagenUrl(),
                suyas.size(), premio != null, premio == null ? null : premio.getDetallePremio(),
                premio == null ? null : premio.getEdicion().getAnio());
    }

    private AutorResumen autor(Persona persona, List<PiezaMusical> suyas) {
        return new AutorResumen(persona.getId(), persona.nombreCompleto(), suyas.size(),
                (int) suyas.stream().filter(PiezaMusical::isTienePremio).count());
    }

    private FichaAgrupacion.Participacion participacion(Inscripcion inscripcion) {
        List<Actuacion> suyas = actuaciones.findByInscripcion(inscripcion);
        List<BigDecimal> medias = suyas.stream()
                .flatMap(a -> a.getPuntuacionTotal().stream())
                .map(Nota::valor)
                .toList();
        Nota media = medias.isEmpty() ? null : new Nota(medias.stream()
                .reduce(BigDecimal.ZERO, BigDecimal::add)
                .divide(BigDecimal.valueOf(medias.size()), 2, RoundingMode.HALF_UP));
        return new FichaAgrupacion.Participacion(inscripcion.getId(), inscripcion.getEdicion().getAnio(),
                inscripcion.getNombreEnEdicion(),
                inscripcion.getComponentes().stream().map(ComponenteResumen::of).toList(),
                suyas.size(), media, inscripcion.getDetallePremio());
    }

    private Edicion edicion(UUID id) {
        return ediciones.findById(id).orElseThrow(() -> new NotFoundException("la edición", id));
    }
}
