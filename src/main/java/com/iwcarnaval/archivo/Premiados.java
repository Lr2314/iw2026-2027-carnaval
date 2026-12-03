package com.iwcarnaval.archivo;

import com.iwcarnaval.actuacion.PiezaResumen;
import com.iwcarnaval.agrupacion.Modalidad;

import java.util.List;
import java.util.UUID;

/** DTO: agrupaciones y piezas premiadas, para la sección de premiados del portal. */
public record Premiados(List<PremioAgrupacion> agrupaciones, List<PiezaResumen> piezas) {

    /** Un premio concedido a una agrupación en una edición. */
    public record PremioAgrupacion(UUID agrupacionId, String nombre, Modalidad modalidad, String imagenUrl,
                                   int anio, String detalle) {
    }
}
