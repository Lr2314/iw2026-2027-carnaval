package com.iwcarnaval.archivo;

import com.iwcarnaval.agrupacion.AgrupacionResumen;
import com.iwcarnaval.agrupacion.ComponenteResumen;
import com.iwcarnaval.common.Nota;

import java.util.List;
import java.util.UUID;

/**
 * DTO: ficha pública de una agrupación con su historial año a año
 * (componentes, resultados y premios de cada participación).
 */
public record FichaAgrupacion(AgrupacionResumen agrupacion, List<Participacion> participaciones) {

    /**
     * Una participación de la agrupación en una edición.
     *
     * @param nombre         nombre con el que concursó ese año
     * @param puntuacionMedia media de las notas de todas sus actuaciones, o {@code null} si no hay
     * @param detallePremio  premio de esa edición, o {@code null}
     */
    public record Participacion(UUID inscripcionId, int anio, String nombre, List<ComponenteResumen> componentes,
                                int actuaciones, Nota puntuacionMedia, String detallePremio) {
    }
}
