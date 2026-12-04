package com.iwcarnaval.jurado;

import java.util.UUID;

/** DTO: datos de un miembro del jurado. */
public record JuradoResumen(UUID id, String nombreCompleto, String especialidad, String username) {

    public static JuradoResumen of(Jurado j) {
        return new JuradoResumen(j.getId(), j.getPersona().nombreCompleto(), j.getEspecialidad(),
                j.getUsuario().getUsername());
    }
}
