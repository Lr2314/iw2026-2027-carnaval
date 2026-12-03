package com.iwcarnaval.agrupacion;

import com.iwcarnaval.edicion.ReglasModalidad;

import java.time.LocalDate;
import java.util.List;
import java.util.Set;

/**
 * DTO: todos los datos de una inscripción para su pantalla de gestión, con la lista de comprobación
 * de las bases ya calculada.
 *
 * @param problemas            incumplimientos de las bases que impiden presentar la inscripción
 * @param primeraActuacion     fecha de la primera actuación programada, o {@code null}
 * @param limiteProyecto       último día para entregar el proyecto de escenografía, o {@code null} si no hay actuación
 */
public record InscripcionDetalle(InscripcionResumen resumen, ReglasModalidad reglas, String motivoSubsanacion,
                                 EntidadPresentadora entidad, DocumentacionInscripcion documentacion,
                                 PersonaResumen representanteLegal, PersonaResumen portavoz,
                                 PersonaResumen direccionMusical, PersonaResumen direccionEscenica,
                                 Set<PersonaResumen> autoresLetra, Set<PersonaResumen> autoresMusica,
                                 List<ComponenteResumen> componentes, List<String> problemas,
                                 LocalDate primeraActuacion, LocalDate limiteProyecto, boolean editable) {
}
