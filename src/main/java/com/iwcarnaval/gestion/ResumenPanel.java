package com.iwcarnaval.gestion;

import com.iwcarnaval.agrupacion.EstadoInscripcion;
import com.iwcarnaval.agrupacion.InscripcionResumen;
import com.iwcarnaval.edicion.EdicionResumen;

import java.util.List;
import java.util.Map;

/**
 * DTO: indicadores del panel de gestión para la edición en curso.
 *
 * @param edicion               edición en curso, o {@code null} si no hay ninguna abierta
 * @param inscripcionesPorEstado número de inscripciones en cada estado
 * @param requierenAtencion     inscripciones en borrador o con subsanación pendiente
 */
public record ResumenPanel(EdicionResumen edicion, Map<EstadoInscripcion, Long> inscripcionesPorEstado,
                           long agrupaciones, long agrupacionesPremiadas, long actuacionesProgramadas,
                           long actuacionesConRepertorioIncompleto, List<InscripcionResumen> requierenAtencion) {
}
