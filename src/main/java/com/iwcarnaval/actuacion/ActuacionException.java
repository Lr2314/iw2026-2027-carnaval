package com.iwcarnaval.actuacion;

import com.iwcarnaval.common.BusinessException;

/** Error de negocio relacionado con actuaciones, sorteo y puntuaciones. */
public class ActuacionException extends BusinessException {

    public ActuacionException(String message) {
        super(message);
    }

    /** La jornada y la inscripción pertenecen a ediciones distintas. */
    public static ActuacionException edicionIncoherente() {
        return new ActuacionException("La jornada y la inscripción pertenecen a ediciones distintas");
    }

    /** Solo pueden actuar las agrupaciones con la inscripción presentada y completa. */
    public static ActuacionException inscripcionNoPresentada(String agrupacion) {
        return new ActuacionException("«" + agrupacion + "» no tiene la inscripción presentada y completa");
    }

    /** Se supera el tiempo máximo en escena. */
    public static ActuacionException tiempoExcedido(int total, int maximo) {
        return new ActuacionException("El tiempo en escena (montaje más actuación) es de " + total
                + " minutos y el máximo es de " + maximo);
    }

    /** Tiempos con valores no válidos. */
    public static ActuacionException tiempoInvalido() {
        return new ActuacionException("Los tiempos de montaje y de actuación deben ser positivos");
    }

    /** El repertorio no cumple la estructura de las bases. */
    public static ActuacionException repertorioIncompleto(java.util.List<String> faltantes) {
        return new ActuacionException("El repertorio no cumple las bases: " + String.join("; ", faltantes));
    }

    /** Se añaden más piezas de un tipo de las que admiten las bases. */
    public static ActuacionException piezasDeMas(String tipo, int maximo) {
        return new ActuacionException("Las bases admiten como máximo " + maximo + " pieza(s) de tipo " + tipo);
    }

    /** La agrupación ya actúa en esa jornada. */
    public static ActuacionException yaActuaEnJornada(String agrupacion) {
        return new ActuacionException("«" + agrupacion + "» ya actúa en esta jornada");
    }

    /** El miembro del jurado ya puntuó esta actuación. */
    public static ActuacionException juradoYaPuntuo(String jurado) {
        return new ActuacionException(jurado + " ya ha puntuado esta actuación");
    }

    /** Orden de actuación no válido. */
    public static ActuacionException ordenInvalido(int orden) {
        return new ActuacionException("El orden de actuación debe ser mayor que 0 (recibido: " + orden + ")");
    }
}
