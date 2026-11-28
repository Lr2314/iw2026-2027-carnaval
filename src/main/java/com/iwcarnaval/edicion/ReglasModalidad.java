package com.iwcarnaval.edicion;

import com.iwcarnaval.agrupacion.Instrumento;

import java.math.BigDecimal;
import java.util.List;
import java.util.Set;

/**
 * Condiciones que las bases del concurso fijan para una modalidad.
 *
 * @param fianza                  importe de la fianza de inscripción
 * @param minComponentes          mínimo de intérpretes (cantantes)
 * @param maxComponentes          máximo de intérpretes
 * @param maxTeatro               máximo de personas con acceso al teatro (intérpretes, rondalla y apoyo)
 * @param minCuerdasVoz           número mínimo de cuerdas de voz distintas (0 si no se exige)
 * @param instrumentosObligatorios instrumentos que debe haber entre los componentes
 * @param repertorio              estructura de repertorio exigida
 */
public record ReglasModalidad(BigDecimal fianza, int minComponentes, int maxComponentes, int maxTeatro,
                              int minCuerdasVoz, Set<Instrumento> instrumentosObligatorios,
                              List<RequisitoPieza> repertorio) {
}
