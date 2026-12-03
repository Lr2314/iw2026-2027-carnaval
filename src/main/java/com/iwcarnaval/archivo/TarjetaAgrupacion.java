package com.iwcarnaval.archivo;

import com.iwcarnaval.agrupacion.Modalidad;

import java.util.UUID;

/**
 * DTO: tarjeta de una agrupación para las rejillas del portal.
 *
 * @param participaciones número de ediciones en que figura como inscrita
 * @param premiada        {@code true} si tiene algún premio en alguna edición
 * @param detallePremio   premio más reciente (p. ej. «1er Premio»), o {@code null}
 * @param anioPremio      año de ese premio, o {@code null}
 */
public record TarjetaAgrupacion(UUID id, String nombre, Modalidad modalidad, String localidad, String imagenUrl,
                                int participaciones, boolean premiada, String detallePremio, Integer anioPremio) {
}
