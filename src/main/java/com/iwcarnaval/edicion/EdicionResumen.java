package com.iwcarnaval.edicion;

import java.time.LocalDate;
import java.util.UUID;

/** DTO: datos de una edición para mostrar. */
public record EdicionResumen(UUID id, int anio, String bases, LocalDate inicioInscripcion,
                             LocalDate finInscripcion, boolean cerrada) {

    public static EdicionResumen of(Edicion e) {
        return new EdicionResumen(e.getId(), e.getAnio(), e.getBases(),
                e.getPlazoInscripcion().inicio(), e.getPlazoInscripcion().fin(), e.isCerrada());
    }
}
