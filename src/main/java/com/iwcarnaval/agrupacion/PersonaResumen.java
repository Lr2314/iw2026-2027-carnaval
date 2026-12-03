package com.iwcarnaval.agrupacion;

import java.util.UUID;

/** DTO: una persona para elegirla en un formulario. No incluye el DNI. */
public record PersonaResumen(UUID id, String nombreCompleto) {

    public static PersonaResumen of(Persona p) {
        return new PersonaResumen(p.getId(), p.nombreCompleto());
    }
}
