package com.iwcarnaval.agrupacion;

/** DTO de formulario: entidad que presenta la agrupación. */
public class EntidadForm {

    private String nombre;
    private String nif;
    private boolean estatutosPresentados;
    private boolean certificadoDigital;

    public String getNombre() { return nombre; }
    public void setNombre(String nombre) { this.nombre = nombre; }

    public String getNif() { return nif; }
    public void setNif(String nif) { this.nif = nif; }

    public boolean isEstatutosPresentados() { return estatutosPresentados; }
    public void setEstatutosPresentados(boolean estatutosPresentados) { this.estatutosPresentados = estatutosPresentados; }

    public boolean isCertificadoDigital() { return certificadoDigital; }
    public void setCertificadoDigital(boolean certificadoDigital) { this.certificadoDigital = certificadoDigital; }
}
