package com.iwcarnaval.edicion;

import com.iwcarnaval.common.EntidadBase;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.FetchType;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import jakarta.persistence.UniqueConstraint;

import java.time.LocalDate;

import static java.util.Objects.requireNonNull;

/**
 * Entidad: una sesión del concurso (un día concreto de una fase).
 *
 * <p>Navegabilidad: la jornada conoce su edición; la edición no guarda la lista de
 * jornadas, se consultan con {@code JornadaRepository}.</p>
 */
@Entity
@Table(name = "jornadas",
        uniqueConstraints = @UniqueConstraint(columnNames = {"edicion_id", "fecha", "fase"}))
public class Jornada extends EntidadBase {

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "edicion_id")
    private Edicion edicion;

    @Column(nullable = false)
    private LocalDate fecha;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private Fase fase;

    /** Constructor para JPA. */
    protected Jornada() {
    }

    /**
     * @param edicion edición a la que pertenece (debe estar abierta)
     * @param fecha   día de la sesión
     * @param fase    fase del concurso
     * @throws EdicionCerradaException si la edición está cerrada
     */
    public Jornada(Edicion edicion, LocalDate fecha, Fase fase) {
        this.edicion = requireNonNull(edicion, "edición");
        edicion.asegurarAbierta();
        setFecha(fecha);
        this.fase = requireNonNull(fase, "fase");
    }

    public Edicion getEdicion() { return edicion; }

    public LocalDate getFecha() { return fecha; }

    /**
     * Cambia la fecha de la sesión (solo con la edición abierta).
     *
     * @param fecha nueva fecha
     */
    public void setFecha(LocalDate fecha) {
        if (edicion != null) {
            edicion.asegurarAbierta();
        }
        this.fecha = requireNonNull(fecha, "fecha");
    }

    public Fase getFase() { return fase; }
}
