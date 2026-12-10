package com.iwcarnaval.gestion;

import com.iwcarnaval.actuacion.ActuacionMapper;
import com.iwcarnaval.actuacion.ActuacionRepository;
import com.iwcarnaval.agrupacion.AgrupacionRepository;
import com.iwcarnaval.agrupacion.EstadoInscripcion;
import com.iwcarnaval.agrupacion.Inscripcion;
import com.iwcarnaval.agrupacion.InscripcionRepository;
import com.iwcarnaval.agrupacion.InscripcionResumen;
import com.iwcarnaval.edicion.Edicion;
import com.iwcarnaval.edicion.EdicionRepository;
import com.iwcarnaval.edicion.EdicionResumen;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.EnumMap;
import java.util.List;
import java.util.Map;

/** Servicio de aplicación: indicadores del panel de gestión (solo lectura). */
@Service
@Transactional(readOnly = true)
public class PanelService {

    private final EdicionRepository ediciones;
    private final InscripcionRepository inscripciones;
    private final AgrupacionRepository agrupaciones;
    private final ActuacionRepository actuaciones;
    private final ActuacionMapper mapper;

    public PanelService(EdicionRepository ediciones, InscripcionRepository inscripciones,
                        AgrupacionRepository agrupaciones, ActuacionRepository actuaciones, ActuacionMapper mapper) {
        this.ediciones = ediciones;
        this.inscripciones = inscripciones;
        this.agrupaciones = agrupaciones;
        this.actuaciones = actuaciones;
        this.mapper = mapper;
    }

    /** @return indicadores de la edición en curso (o solo los generales si no hay ninguna abierta) */
    public ResumenPanel resumen() {
        Edicion edicion = ediciones.findFirstByCerradaFalseOrderByAnioDesc().orElse(null);
        Map<EstadoInscripcion, Long> porEstado = new EnumMap<>(EstadoInscripcion.class);
        for (EstadoInscripcion e : EstadoInscripcion.values()) {
            porEstado.put(e, 0L);
        }
        long premiadas = inscripciones.findAll().stream().filter(Inscripcion::isTienePremio)
                .map(i -> i.getAgrupacion().getId()).distinct().count();
        if (edicion == null) {
            return new ResumenPanel(null, porEstado, agrupaciones.count(), premiadas, 0, 0, List.of());
        }
        List<Inscripcion> deEdicion = inscripciones.findByEdicionOrderByNombreEnEdicionAsc(edicion);
        deEdicion.forEach(i -> porEstado.merge(i.getEstado(), 1L, Long::sum));
        var programadas = actuaciones.findByEdicion(edicion).stream().map(mapper::resumen).toList();
        return new ResumenPanel(EdicionResumen.of(edicion), porEstado, agrupaciones.count(), premiadas,
                programadas.size(), programadas.stream().filter(a -> !a.repertorioCompleto()).count(),
                deEdicion.stream()
                        .filter(i -> i.getEstado() == EstadoInscripcion.BORRADOR
                                || i.getEstado() == EstadoInscripcion.SUBSANACION_PENDIENTE)
                        .map(InscripcionResumen::of).toList());
    }
}
