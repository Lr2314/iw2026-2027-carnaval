package com.iwcarnaval.jurado;

import com.iwcarnaval.agrupacion.Persona;
import com.iwcarnaval.common.BusinessException;
import com.iwcarnaval.common.EntidadBase;
import com.iwcarnaval.usuario.Rol;
import com.iwcarnaval.usuario.Usuario;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.OneToOne;
import jakarta.persistence.Table;

import static java.util.Objects.requireNonNull;

/**
 * Entidad: miembro del jurado.
 *
 * <p>El diagrama de análisis hacía que {@code Jurado} heredase de {@code Usuario}. En diseño se
 * se evita la herencia: un jurado <i>tiene</i> una cuenta de {@link Usuario}
 * con rol {@link Rol#JURADO} y es una {@link Persona}. Así se evita la herencia de JPA.</p>
 */
@Entity
@Table(name = "jurados")
public class Jurado extends EntidadBase {

    @OneToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "persona_id", unique = true)
    private Persona persona;

    @OneToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "usuario_id", unique = true)
    private Usuario usuario;

    /** Tipo de jurado o especialidad (texto libre: pendiente de acordar con el cliente). */
    @Column
    private String especialidad;

    /** Constructor para JPA. */
    protected Jurado() {
    }

    /**
     * @param persona      persona que ejerce de jurado
     * @param usuario      cuenta con la que accede (debe tener rol {@link Rol#JURADO})
     * @param especialidad tipo de jurado (opcional)
     * @throws JuradoInvalidoException si la cuenta no tiene rol de jurado
     */
    public Jurado(Persona persona, Usuario usuario, String especialidad) {
        this.persona = requireNonNull(persona, "persona");
        this.usuario = requireNonNull(usuario, "usuario");
        if (usuario.getRol() != Rol.JURADO) {
            throw new JuradoInvalidoException();
        }
        this.especialidad = especialidad;
    }

    public Persona getPersona() { return persona; }

    public Usuario getUsuario() { return usuario; }

    public String getEspecialidad() { return especialidad; }

    public void setEspecialidad(String especialidad) { this.especialidad = especialidad; }

    /** La cuenta asociada no tiene rol de jurado. */
    public static class JuradoInvalidoException extends BusinessException {
        public JuradoInvalidoException() {
            super("La cuenta de un miembro del jurado debe tener el rol JURADO");
        }
    }
}
