package com.iwcarnaval.agrupacion;

import java.util.UUID;

/** DTO: componente de una inscripción. No incluye el DNI (dato personal no publicable). */
public record ComponenteResumen(UUID id, String nombreCompleto, RolComponente rol, CuerdaVoz cuerdaVoz,
                                Instrumento instrumento) {

    public static ComponenteResumen of(Componente c) {
        return new ComponenteResumen(c.getId(), c.getPersona().nombreCompleto(), c.getRol(), c.getCuerdaVoz(),
                c.getInstrumento());
    }
}
