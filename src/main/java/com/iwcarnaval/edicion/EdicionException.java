package com.iwcarnaval.edicion;

import com.iwcarnaval.common.BusinessException;

/** Error de negocio relacionado con ediciones y jornadas. */
public class EdicionException extends BusinessException {

    public EdicionException(String message) {
        super(message);
    }

    /** Ya existe una edición de ese año. */
    public static EdicionException anioDuplicado(int anio) {
        return new EdicionException("Ya existe la edición " + anio);
    }

    /** Ya existe una jornada de esa fase en esa fecha. */
    public static EdicionException jornadaDuplicada() {
        return new EdicionException("Ya existe una jornada de esa fase en esa fecha");
    }
}
