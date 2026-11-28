package com.iwcarnaval.edicion;

import com.iwcarnaval.actuacion.TipoPieza;

import java.util.Set;

/**
 * Parte de la estructura de repertorio que exigen las bases: cuántas piezas de un tipo (o de uno de
 * varios tipos alternativos) debe llevar la actuación.
 *
 * @param admitidos tipos que cuentan para este requisito
 * @param cantidad  número de piezas exigidas
 */
public record RequisitoPieza(Set<TipoPieza> admitidos, int cantidad) {

    public static RequisitoPieza de(TipoPieza tipo, int cantidad) {
        return new RequisitoPieza(Set.of(tipo), cantidad);
    }

    public static RequisitoPieza unaDe(TipoPieza... tipos) {
        return new RequisitoPieza(Set.of(tipos), 1);
    }
}
