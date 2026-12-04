package com.iwcarnaval.jurado;

import jakarta.validation.constraints.NotBlank;

/** DTO de formulario: alta de un miembro del jurado y de su cuenta de acceso. */
public class JuradoForm {

    @NotBlank(message = "Indica el nombre")
    private String nombre;

    @NotBlank(message = "Indica los apellidos")
    private String apellidos;

    private String especialidad;

    @NotBlank(message = "Indica el nombre de usuario")
    private String username;

    @NotBlank(message = "Indica la contraseña")
    private String password;

    private String email;

    public String getNombre() { return nombre; }
    public void setNombre(String nombre) { this.nombre = nombre; }

    public String getApellidos() { return apellidos; }
    public void setApellidos(String apellidos) { this.apellidos = apellidos; }

    public String getEspecialidad() { return especialidad; }
    public void setEspecialidad(String especialidad) { this.especialidad = especialidad; }

    public String getUsername() { return username; }
    public void setUsername(String username) { this.username = username; }

    public String getPassword() { return password; }
    public void setPassword(String password) { this.password = password; }

    public String getEmail() { return email; }
    public void setEmail(String email) { this.email = email; }
}
