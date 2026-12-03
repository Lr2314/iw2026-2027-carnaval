package com.iwcarnaval.agrupacion;

import java.util.UUID;

/** DTO: lo que las vistas muestran de una agrupación. Sin asociaciones: la vista no depende de la entidad. */
public record AgrupacionResumen(UUID id, String nombre, Modalidad modalidad, String localidad, String imagenUrl) {

    /** Mapper entidad a DTO. */
    public static AgrupacionResumen of(Agrupacion a) {
        return new AgrupacionResumen(a.getId(), a.getNombre(), a.getModalidad(), a.getLocalidad(), a.getImagenUrl());
    }
}
