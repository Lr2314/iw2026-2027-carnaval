package com.iwcarnaval.agrupacion;

import jakarta.validation.constraints.NotBlank;

/** DTO de formulario: alta rápida de una persona (representante, dirección, autoría...). */
public class PersonaForm {

    @NotBlank(message = "Indica el nombre")
    private String nombre;

    @NotBlank(message = "Indica los apellidos")
    private String apellidos;

    private String dni;

    public String getNombre() { return nombre; }
    public void setNombre(String nombre) { this.nombre = nombre; }

    public String getApellidos() { return apellidos; }
    public void setApellidos(String apellidos) { this.apellidos = apellidos; }

    public String getDni() { return dni; }
    public void setDni(String dni) { this.dni = dni; }
}
