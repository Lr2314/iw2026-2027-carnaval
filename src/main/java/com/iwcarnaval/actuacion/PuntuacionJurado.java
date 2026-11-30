package com.iwcarnaval.actuacion;

import com.iwcarnaval.common.EntidadBase;
import com.iwcarnaval.common.Nota;
import com.iwcarnaval.jurado.Jurado;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import jakarta.persistence.UniqueConstraint;

import static java.util.Objects.requireNonNull;

/**
 * Entidad: la nota que un miembro del jurado da a una actuación.
 *
 * <p>Relación entre {@link Jurado} y {@link Actuacion} con datos propios
 * (nota y observaciones). Solo se crea a través de {@link Actuacion#puntuar}, que aplica las reglas.</p>
 */
@Entity
@Table(name = "puntuaciones",
        uniqueConstraints = @UniqueConstraint(columnNames = {"actuacion_id", "jurado_id"}))
public class PuntuacionJurado extends EntidadBase {

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "actuacion_id")
    private Actuacion actuacion;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "jurado_id")
    private Jurado jurado;

    @Column(nullable = false, precision = 4, scale = 2)
    private Nota nota;

    @Column(length = 2000)
    private String observaciones;

    /** Constructor para JPA. */
    protected PuntuacionJurado() {
    }

    PuntuacionJurado(Actuacion actuacion, Jurado jurado, Nota nota, String observaciones) {
        this.actuacion = requireNonNull(actuacion, "actuación");
        this.jurado = requireNonNull(jurado, "jurado");
        this.nota = requireNonNull(nota, "nota");
        this.observaciones = observaciones;
    }

    public Actuacion getActuacion() { return actuacion; }

    public Jurado getJurado() { return jurado; }

    public Nota getNota() { return nota; }

    public String getObservaciones() { return observaciones; }
}
