package com.iwcarnaval.edicion;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;

import java.time.LocalDate;

/** DTO de formulario: datos para convocar una edición. */
public class EdicionForm {

    @NotNull(message = "Indica el año")
    @Min(value = Edicion.ANIO_MINIMO, message = "Año no válido")
    private Integer anio;

    private String bases;

    @NotNull(message = "Indica el inicio del plazo")
    private LocalDate inicioInscripcion;

    @NotNull(message = "Indica el fin del plazo")
    private LocalDate finInscripcion;

    public Integer getAnio() { return anio; }
    public void setAnio(Integer anio) { this.anio = anio; }

    public String getBases() { return bases; }
    public void setBases(String bases) { this.bases = bases; }

    public LocalDate getInicioInscripcion() { return inicioInscripcion; }
    public void setInicioInscripcion(LocalDate inicioInscripcion) { this.inicioInscripcion = inicioInscripcion; }

    public LocalDate getFinInscripcion() { return finInscripcion; }
    public void setFinInscripcion(LocalDate finInscripcion) { this.finInscripcion = finInscripcion; }
}
