package com.iwcarnaval.edicion;

import com.iwcarnaval.common.BusinessException;

/** Se intenta inscribir una agrupación fuera del plazo de inscripción. */
public class PlazoCerradoException extends BusinessException {

    public PlazoCerradoException(int anio) {
        super("La edición " + anio + " no admite inscripciones en esta fecha");
    }
}
