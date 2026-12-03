package com.iwcarnaval.agrupacion;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.UUID;

/** DTO: una inscripción con los datos de su agrupación y su edición, lista para mostrar en listados. */
public record InscripcionResumen(UUID id, UUID agrupacionId, UUID edicionId, int anio, String nombre,
                                 Modalidad modalidad, String localidad, String imagenUrl,
                                 EstadoInscripcion estado, LocalDate fechaInscripcion, BigDecimal fianza,
                                 int numeroComponentes, boolean tienePremio, String detallePremio) {

    /** Mapper entidad a DTO (debe llamarse dentro de la transacción del servicio). */
    public static InscripcionResumen of(Inscripcion i) {
        Agrupacion a = i.getAgrupacion();
        return new InscripcionResumen(i.getId(), a.getId(), i.getEdicion().getId(), i.getEdicion().getAnio(),
                i.getNombreEnEdicion(), a.getModalidad(), a.getLocalidad(), a.getImagenUrl(),
                i.getEstado(), i.getFechaInscripcion(), i.getFianza(),
                i.getComponentes().size(), i.isTienePremio(), i.getDetallePremio());
    }
}
