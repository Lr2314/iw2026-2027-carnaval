package com.iwcarnaval.edicion;

import com.iwcarnaval.common.BusinessException;
import jakarta.persistence.Embeddable;

import java.time.LocalDate;
import java.util.Objects;

/**
 * Objeto valor: periodo en que pueden inscribirse las agrupaciones.
 *
 * <p>Un plazo con el fin antes del inicio no llega a existir.
 * Es {@code @Embeddable}: sus dos fechas se guardan en columnas de la tabla de la edición.</p>
 *
 * @param inicio primer día de inscripción (incluido)
 * @param fin    último día de inscripción (incluido)
 */
@Embeddable
public record PlazoInscripcion(LocalDate inicio, LocalDate fin) {

    /** Constructor compacto: valida las fechas. */
    public PlazoInscripcion {
        Objects.requireNonNull(inicio, "inicio del plazo");
        Objects.requireNonNull(fin, "fin del plazo");
        if (fin.isBefore(inicio)) {
            throw new PlazoInvalidoException();
        }
    }

    /**
     * @param dia fecha a comprobar
     * @return {@code true} si el día está dentro del plazo (extremos incluidos)
     */
    public boolean contiene(LocalDate dia) {
        return !dia.isBefore(inicio) && !dia.isAfter(fin);
    }

    /** El plazo termina antes de empezar. */
    public static class PlazoInvalidoException extends BusinessException {
        public PlazoInvalidoException() {
            super("El fin del plazo de inscripción no puede ser anterior a su inicio");
        }
    }
}
