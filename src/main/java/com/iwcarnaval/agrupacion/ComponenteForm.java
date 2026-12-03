package com.iwcarnaval.agrupacion;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

/** DTO de formulario: datos para añadir un componente a una inscripción. El DNI o NIE es obligatorio. */
public class ComponenteForm {

    @NotBlank(message = "Indica el nombre")
    private String nombre;

    @NotBlank(message = "Indica los apellidos")
    private String apellidos;

    @NotBlank(message = "Indica el DNI o NIE")
    private String dni;

    @NotNull(message = "Elige el papel")
    private RolComponente rol = RolComponente.INTERPRETE;

    private CuerdaVoz cuerdaVoz;

    private Instrumento instrumento;

    public String getNombre() { return nombre; }
    public void setNombre(String nombre) { this.nombre = nombre; }

    public String getApellidos() { return apellidos; }
    public void setApellidos(String apellidos) { this.apellidos = apellidos; }

    public String getDni() { return dni; }
    public void setDni(String dni) { this.dni = dni; }

    public RolComponente getRol() { return rol; }
    public void setRol(RolComponente rol) { this.rol = rol; }

    public CuerdaVoz getCuerdaVoz() { return cuerdaVoz; }
    public void setCuerdaVoz(CuerdaVoz cuerdaVoz) { this.cuerdaVoz = cuerdaVoz; }

    public Instrumento getInstrumento() { return instrumento; }
    public void setInstrumento(Instrumento instrumento) { this.instrumento = instrumento; }
}
