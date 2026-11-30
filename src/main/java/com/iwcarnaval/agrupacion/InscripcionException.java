package com.iwcarnaval.agrupacion;

import com.iwcarnaval.common.BusinessException;

import java.util.List;

/** Error de negocio relacionado con inscripciones y componentes. */
public class InscripcionException extends BusinessException {

    private final List<String> problemas;

    public InscripcionException(String message) {
        this(message, List.of());
    }

    private InscripcionException(String message, List<String> problemas) {
        super(message);
        this.problemas = List.copyOf(problemas);
    }

    /** @return incumplimientos concretos, cuando el error agrupa varios (vacío en el resto) */
    public List<String> getProblemas() {
        return problemas;
    }

    /** La agrupación ya está inscrita en la edición. */
    public static InscripcionException yaInscrita(String agrupacion, int anio) {
        return new InscripcionException("«" + agrupacion + "» ya está inscrita en la edición " + anio);
    }

    /** La persona ya figura como componente de la inscripción. */
    public static InscripcionException componenteDuplicado(String persona) {
        return new InscripcionException(persona + " ya es componente de esta agrupación");
    }

    /** Los componentes deben tener DNI o NIE. */
    public static InscripcionException componenteSinDni(String persona) {
        return new InscripcionException("Para inscribir a " + persona + " como componente hay que indicar su DNI o NIE");
    }

    /** La inscripción no está en un estado que permita la operación. */
    public static InscripcionException estadoNoPermitido(String operacion, EstadoInscripcion estado) {
        return new InscripcionException("No se puede " + operacion + " una inscripción en estado " + estado);
    }

    /** Se supera un límite de componentes fijado por las bases. */
    public static InscripcionException limiteSuperado(String descripcion) {
        return new InscripcionException(descripcion);
    }

    /** La inscripción no cumple todos los requisitos de las bases para presentarse. */
    public static InscripcionException incompleta(List<String> problemas) {
        return new InscripcionException("La inscripción no cumple las bases: " + String.join("; ", problemas), problemas);
    }

    /** El proyecto de escenografía se entrega fuera de plazo. */
    public static InscripcionException proyectoFueraDePlazo(java.time.LocalDate limite) {
        return new InscripcionException("El proyecto de escenografía debe entregarse como máximo el " + limite
                + " (30 días naturales antes de la primera actuación)");
    }

    /** Premio sin detalle. */
    public static InscripcionException premioSinDetalle() {
        return new InscripcionException("Indica el premio concedido (por ejemplo, «1er Premio»)");
    }
}
