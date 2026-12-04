package com.iwcarnaval.edicion;

import java.time.LocalDate;
import java.util.UUID;

/** DTO: una jornada del calendario del concurso. */
public record JornadaResumen(UUID id, UUID edicionId, int anio, LocalDate fecha, Fase fase) {

    public static JornadaResumen of(Jornada j) {
        return new JornadaResumen(j.getId(), j.getEdicion().getId(), j.getEdicion().getAnio(),
                j.getFecha(), j.getFase());
    }
}
