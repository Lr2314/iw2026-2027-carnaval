package com.iwcarnaval.actuacion;

import com.iwcarnaval.agrupacion.Modalidad;
import com.iwcarnaval.common.Nota;
import com.iwcarnaval.edicion.Fase;

import java.time.LocalDate;
import java.util.List;
import java.util.UUID;

/**
 * DTO: una actuación lista para mostrar (orden de actuación, resultados, pantalla del jurado).
 *
 * @param puntuacionTotal  media de las notas, o {@code null} si todavía nadie ha puntuado
 * @param piezas           títulos de las piezas que interpreta
 * @param repertorioFaltante lo que falta para cumplir la estructura de repertorio de las bases
 */
public record ActuacionResumen(UUID id, UUID inscripcionId, UUID agrupacionId, String agrupacion,
                               Modalidad modalidad, int anio, LocalDate fecha, Fase fase,
                               Integer orden, Integer minutosMontaje, Integer minutosActuacion,
                               int numeroPuntuaciones, Nota puntuacionTotal, List<String> piezas,
                               List<String> repertorioFaltante) {

    /** @return {@code true} si el repertorio cumple las bases */
    public boolean repertorioCompleto() {
        return repertorioFaltante.isEmpty();
    }
}
