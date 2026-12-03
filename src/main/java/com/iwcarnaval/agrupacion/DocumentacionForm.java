package com.iwcarnaval.agrupacion;

/** DTO de formulario: documentación recibida (sin el proyecto de escenografía, que tiene su propio plazo). */
public class DocumentacionForm {

    private boolean hojaInscripcionFirmada;
    private boolean boletinInscripcion;
    private boolean resguardoFianza;

    public boolean isHojaInscripcionFirmada() { return hojaInscripcionFirmada; }
    public void setHojaInscripcionFirmada(boolean valor) { this.hojaInscripcionFirmada = valor; }

    public boolean isBoletinInscripcion() { return boletinInscripcion; }
    public void setBoletinInscripcion(boolean valor) { this.boletinInscripcion = valor; }

    public boolean isResguardoFianza() { return resguardoFianza; }
    public void setResguardoFianza(boolean valor) { this.resguardoFianza = valor; }
}
