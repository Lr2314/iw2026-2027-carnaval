package com.iwcarnaval.agrupacion;

import jakarta.persistence.Column;
import jakarta.persistence.Embeddable;

import java.time.LocalDate;

/**
 * Objeto valor: estado de la documentación que acompaña a la inscripción.
 *
 * @param hojaInscripcionFirmada     hoja de inscripción firmada recibida
 * @param boletinInscripcion         boletín de inscripción recibido
 * @param resguardoFianza            resguardo de la fianza recibido (o fianza cobrada por la pasarela)
 * @param proyectoEscenografiaEntregado fecha de entrega del proyecto de escenografía, o {@code null} si falta
 */
@Embeddable
public record DocumentacionInscripcion(@Column(name = "doc_hoja_firmada") boolean hojaInscripcionFirmada,
                                       @Column(name = "doc_boletin") boolean boletinInscripcion,
                                       @Column(name = "doc_resguardo_fianza") boolean resguardoFianza,
                                       @Column(name = "doc_proyecto_escenografia")
                                       LocalDate proyectoEscenografiaEntregado) {

    /** @return documentación sin nada entregado */
    public static DocumentacionInscripcion vacia() {
        return new DocumentacionInscripcion(false, false, false, null);
    }

    /** @return {@code true} si están los tres documentos obligatorios para presentar la inscripción */
    public boolean obligatoriaCompleta() {
        return hojaInscripcionFirmada && boletinInscripcion && resguardoFianza;
    }

    /** @return copia con el resguardo de fianza marcado como recibido */
    public DocumentacionInscripcion conResguardoFianza() {
        return new DocumentacionInscripcion(hojaInscripcionFirmada, boletinInscripcion, true,
                proyectoEscenografiaEntregado);
    }

    /** @return copia con la fecha de entrega del proyecto de escenografía */
    public DocumentacionInscripcion conProyecto(LocalDate entrega) {
        return new DocumentacionInscripcion(hojaInscripcionFirmada, boletinInscripcion, resguardoFianza, entrega);
    }
}
