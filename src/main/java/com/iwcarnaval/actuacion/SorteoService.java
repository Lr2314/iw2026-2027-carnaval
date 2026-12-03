package com.iwcarnaval.actuacion;

import com.iwcarnaval.agrupacion.Inscripcion;
import com.iwcarnaval.agrupacion.InscripcionRepository;
import com.iwcarnaval.common.NotFoundException;
import com.iwcarnaval.edicion.Jornada;
import com.iwcarnaval.edicion.JornadaRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.UUID;
import java.util.random.RandomGenerator;

/**
 * Servicio de aplicación: programación de actuaciones y sorteo del orden de salida
 * (requisito funcional 3, «Sorteo de fechas»).
 *
 * <p>El generador aleatorio se <b>inyecta</b> (como el {@code Clock}): una prueba puede pasarle uno
 * con semilla fija y comprobar el resultado.</p>
 */
@Service
@Transactional
public class SorteoService {

    private final ActuacionRepository actuaciones;
    private final JornadaRepository jornadas;
    private final InscripcionRepository inscripciones;
    private final RandomGenerator random;
    private final ActuacionMapper mapper;

    public SorteoService(ActuacionRepository actuaciones, JornadaRepository jornadas,
                         InscripcionRepository inscripciones, RandomGenerator random,
                         ActuacionMapper mapper) {
        this.actuaciones = actuaciones;
        this.jornadas = jornadas;
        this.inscripciones = inscripciones;
        this.random = random;
        this.mapper = mapper;
    }

    /**
     * Incluye a una agrupación en una jornada.
     *
     * @param jornadaId     jornada
     * @param inscripcionId inscripción presentada de la agrupación
     * @throws ActuacionException si la agrupación ya actúa ese día, no está inscrita, no entregó a tiempo el proyecto o es de otra edición
     */
    public ActuacionResumen programar(UUID jornadaId, UUID inscripcionId) {
        Jornada jornada = buscarJornada(jornadaId);
        Inscripcion inscripcion = inscripciones.findById(inscripcionId)
                .orElseThrow(() -> new NotFoundException("la inscripción", inscripcionId));
        if (actuaciones.existsByJornadaAndInscripcion(jornada, inscripcion)) {
            throw ActuacionException.yaActuaEnJornada(inscripcion.getNombreEnEdicion());
        }
        inscripcion.comprobarProyectoAntesDe(jornada.getFecha());   // proyecto entregado con 30 días de antelación
        Actuacion actuacion = new Actuacion(jornada, inscripcion);   // la entidad valida el resto
        return mapper.resumen(actuaciones.save(actuacion));
    }

    /**
     * Quita una actuación de la jornada (solo si no tiene puntuaciones).
     *
     * @param actuacionId actuación
     */
    public void desprogramar(UUID actuacionId) {
        Actuacion actuacion = actuaciones.findById(actuacionId)
                .orElseThrow(() -> new NotFoundException("la actuación", actuacionId));
        actuacion.getEdicion().asegurarAbierta();
        if (!actuacion.getPuntuaciones().isEmpty()) {
            throw new ActuacionException("No se puede quitar una actuación que ya tiene puntuaciones");
        }
        actuaciones.delete(actuacion);
    }

    /**
     * Sortea el orden de salida de las actuaciones de una jornada: baraja las agrupaciones con
     * inscripción confirmada y les asigna las posiciones 1, 2, 3...
     *
     * @param jornadaId jornada que se sortea
     * @return las actuaciones ya ordenadas
     */
    public List<ActuacionResumen> sortear(UUID jornadaId) {
        Jornada jornada = buscarJornada(jornadaId);
        List<Actuacion> lista = new ArrayList<>(actuaciones.findByJornadaOrderByOrdenActuacionAsc(jornada)
                .stream().filter(a -> a.getInscripcion().isInscrita()).toList());
        Collections.shuffle(lista, random);
        for (int i = 0; i < lista.size(); i++) {
            lista.get(i).asignarOrden(i + 1);
        }
        return lista.stream().map(mapper::resumen).toList();
    }

    /**
     * Registra el tiempo en escena de una actuación: montaje más actuación no pueden superar los 45 minutos.
     *
     * @param actuacionId       actuación
     * @param minutosMontaje    minutos de montaje
     * @param minutosActuacion  minutos de actuación
     * @throws ActuacionException si el total supera el máximo de las bases
     */
    public ActuacionResumen registrarTiempos(UUID actuacionId, int minutosMontaje, int minutosActuacion) {
        Actuacion actuacion = actuaciones.findById(actuacionId)
                .orElseThrow(() -> new NotFoundException("la actuación", actuacionId));
        actuacion.registrarTiempos(minutosMontaje, minutosActuacion);
        return mapper.resumen(actuacion);
    }

    /** @return las actuaciones de una jornada por orden de salida */
    @Transactional(readOnly = true)
    public List<ActuacionResumen> deJornada(UUID jornadaId) {
        return actuaciones.findByJornadaOrderByOrdenActuacionAsc(buscarJornada(jornadaId)).stream()
                .map(mapper::resumen).toList();
    }

    private Jornada buscarJornada(UUID id) {
        return jornadas.findById(id).orElseThrow(() -> new NotFoundException("la jornada", id));
    }
}
