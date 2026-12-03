package com.iwcarnaval.archivo;

import com.iwcarnaval.actuacion.PiezaResumen;

import java.util.List;

/** DTO: ficha pública de un autor con su obra catalogada. */
public record AutorFicha(AutorResumen autor, List<PiezaResumen> piezas) {
}
