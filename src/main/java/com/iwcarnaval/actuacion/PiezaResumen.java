package com.iwcarnaval.actuacion;

import java.util.List;
import java.util.UUID;

/**
 * DTO: una pieza del repertorio con su contexto.
 *
 * @param interpretaciones texto «Agrupación (año)» de cada actuación en que se interpretó
 */
public record PiezaResumen(UUID id, String titulo, TipoPieza tipo, UUID autorId, String autor, String musica,
                           String letra, String estribillo, boolean tienePremio, String detallePremio,
                           List<String> interpretaciones) {

    public static PiezaResumen of(PiezaMusical p, List<String> interpretaciones) {
        return new PiezaResumen(p.getId(), p.getTitulo(), p.getTipo(),
                p.getAutor() == null ? null : p.getAutor().getId(),
                p.getAutor() == null ? null : p.getAutor().nombreCompleto(), p.getMusica(), p.getLetra(),
                p.getEstribillo(), p.isTienePremio(), p.getDetallePremio(), interpretaciones);
    }
}
