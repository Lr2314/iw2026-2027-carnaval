package com.iwcarnaval.agrupacion;

import jakarta.persistence.Column;
import jakarta.persistence.Embeddable;

/**
 * Objeto valor: entidad que presenta la agrupación al concurso.
 *
 * @param nombre              nombre de la entidad
 * @param nif                 CIF o DNI de la entidad, con su dígito de control comprobado
 * @param estatutosPresentados si la entidad ha presentado sus estatutos
 * @param certificadoDigital  si la entidad dispone de certificado digital
 */
@Embeddable
public record EntidadPresentadora(@Column(name = "entidad_nombre") String nombre,
                                  @Column(name = "entidad_nif") String nif,
                                  @Column(name = "entidad_estatutos") boolean estatutosPresentados,
                                  @Column(name = "entidad_certificado_digital") boolean certificadoDigital) {

    /** Constructor compacto: si hay documento de identificación, debe ser válido. */
    public EntidadPresentadora {
        if (nif != null && !nif.isBlank()) {
            nif = new com.iwcarnaval.common.Nif(nif).valor();
        } else {
            nif = null;
        }
        nombre = (nombre == null || nombre.isBlank()) ? null : nombre.trim();
    }

    /** @return entidad sin datos, para una inscripción recién creada */
    public static EntidadPresentadora vacia() {
        return new EntidadPresentadora(null, null, false, false);
    }

    /** @return {@code true} si constan el nombre y el documento de la entidad */
    public boolean completa() {
        return nombre != null && nif != null;
    }
}
