package com.iwcarnaval.archivo;

import java.util.UUID;

/** DTO: un autor de letras con el número de sus piezas catalogadas y cuántas están premiadas. */
public record AutorResumen(UUID id, String nombreCompleto, int piezas, int piezasPremiadas) {
}
