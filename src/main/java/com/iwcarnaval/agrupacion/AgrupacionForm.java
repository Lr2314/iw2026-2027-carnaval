package com.iwcarnaval.agrupacion;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

/**
 * DTO de formulario: datos editables de una agrupación. Las anotaciones de Bean Validation las aplica
 * el {@code BeanValidationBinder} de Vaadin a cada campo.
 */
public class AgrupacionForm {

    @NotBlank(message = "Indica el nombre")
    private String nombre;

    @NotNull(message = "Elige la modalidad")
    private Modalidad modalidad;

    private String localidad;

    private String imagenUrl;

    public String getNombre() { return nombre; }
    public void setNombre(String nombre) { this.nombre = nombre; }

    public Modalidad getModalidad() { return modalidad; }
    public void setModalidad(Modalidad modalidad) { this.modalidad = modalidad; }

    public String getLocalidad() { return localidad; }
    public void setLocalidad(String localidad) { this.localidad = localidad; }

    public String getImagenUrl() { return imagenUrl; }
    public void setImagenUrl(String imagenUrl) { this.imagenUrl = imagenUrl; }
}
