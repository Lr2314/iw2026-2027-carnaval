package com.iwcarnaval.edicion;

import com.iwcarnaval.common.BusinessException;

/** Se intenta modificar una edición ya cerrada (su contenido se conserva íntegro). */
public class EdicionCerradaException extends BusinessException {

    public EdicionCerradaException(int anio) {
        super("La edición " + anio + " está cerrada y no puede modificarse");
    }
}
