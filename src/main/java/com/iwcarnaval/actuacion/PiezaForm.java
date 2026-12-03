package com.iwcarnaval.actuacion;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

/** DTO de formulario: datos de una pieza del repertorio. */
public class PiezaForm {

    @NotBlank(message = "Indica el título")
    private String titulo;

    @NotNull(message = "Elige el tipo")
    private TipoPieza tipo;

    private String letra;
    private String estribillo;
    private boolean tienePremio;
    private String detallePremio;
    private String musica;
    private String autorNombre;
    private String autorApellidos;

    public String getTitulo() { return titulo; }
    public void setTitulo(String titulo) { this.titulo = titulo; }

    public TipoPieza getTipo() { return tipo; }
    public void setTipo(TipoPieza tipo) { this.tipo = tipo; }

    public String getLetra() { return letra; }
    public void setLetra(String letra) { this.letra = letra; }

    public String getEstribillo() { return estribillo; }
    public void setEstribillo(String estribillo) { this.estribillo = estribillo; }

    public boolean isTienePremio() { return tienePremio; }
    public void setTienePremio(boolean tienePremio) { this.tienePremio = tienePremio; }

    public String getDetallePremio() { return detallePremio; }
    public void setDetallePremio(String detallePremio) { this.detallePremio = detallePremio; }

    public String getMusica() { return musica; }
    public void setMusica(String musica) { this.musica = musica; }

    public String getAutorNombre() { return autorNombre; }
    public void setAutorNombre(String autorNombre) { this.autorNombre = autorNombre; }

    public String getAutorApellidos() { return autorApellidos; }
    public void setAutorApellidos(String autorApellidos) { this.autorApellidos = autorApellidos; }
}
