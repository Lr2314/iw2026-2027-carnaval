package com.iwcarnaval.agrupacion;

import com.iwcarnaval.common.EntidadBase;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.FetchType;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;

import static java.util.Objects.requireNonNull;

/**
 * Entidad: una persona que forma parte de una agrupación <b>en una edición concreta</b>.
 *
 * <p>Los componentes cambian cada año, por eso cuelgan de la inscripción y no de la agrupación. Al
 * construirse se registra en la inscripción, que comprueba que no esté repetido. Todo componente debe tener
 * DNI o NIE.</p>
 */
@Entity
@Table(name = "componentes")
public class Componente extends EntidadBase {

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "persona_id")
    private Persona persona;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "inscripcion_id")
    private Inscripcion inscripcion;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private RolComponente rol;

    @Enumerated(EnumType.STRING)
    private CuerdaVoz cuerdaVoz;

    @Enumerated(EnumType.STRING)
    private Instrumento instrumento;

    /** Constructor para JPA. */
    protected Componente() {
    }

    /**
     * @param persona     persona que participa (debe tener DNI o NIE)
     * @param inscripcion inscripción a la que se añade
     * @param rol         papel dentro de la agrupación
     * @param cuerdaVoz   cuerda de voz (solo para intérpretes; puede ser {@code null})
     * @param instrumento instrumento que toca (puede ser {@code null})
     * @throws InscripcionException si la persona ya es componente o no tiene DNI
     */
    public Componente(Persona persona, Inscripcion inscripcion, RolComponente rol, CuerdaVoz cuerdaVoz,
                      Instrumento instrumento) {
        this.persona = requireNonNull(persona, "persona");
        this.inscripcion = requireNonNull(inscripcion, "inscripción");
        this.rol = requireNonNull(rol, "rol");
        this.cuerdaVoz = rol == RolComponente.INTERPRETE ? cuerdaVoz : null;
        this.instrumento = instrumento;
        if (persona.getDni() == null) {
            throw InscripcionException.componenteSinDni(persona.nombreCompleto());
        }
        inscripcion.agregarComponente(this);
    }

    public Persona getPersona() { return persona; }

    public Inscripcion getInscripcion() { return inscripcion; }

    public RolComponente getRol() { return rol; }

    public CuerdaVoz getCuerdaVoz() { return cuerdaVoz; }

    public Instrumento getInstrumento() { return instrumento; }
}
