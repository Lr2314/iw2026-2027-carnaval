package com.iwcarnaval.actuacion;

import com.iwcarnaval.agrupacion.Persona;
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
 * Entidad: una pieza del repertorio (pasodoble, cuplé, presentación...) con su letra y autoría.
 *
 * <p>Es la base del «repertorio» público: letras publicadas con su contexto.</p>
 */
@Entity
@Table(name = "piezas")
public class PiezaMusical extends EntidadBase {

    @Column(nullable = false)
    private String titulo;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private TipoPieza tipo;

    @Column(length = 20000)
    private String letra;

    /** Autoría de la letra. Una persona puede ser autora de muchas piezas. */
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "autor_id")
    private Persona autor;

    /** Autoría de la música (texto libre). */
    private String musica;

    /** Estribillo de la pieza (los cuplés llevan estribillo). */
    @Column(length = 2000)
    private String estribillo;

    @Column(nullable = false)
    private boolean tienePremio;

    private String detallePremio;

    /** Constructor para JPA. */
    protected PiezaMusical() {
    }

    /**
     * @param titulo título de la pieza
     * @param tipo   tipo de pieza
     * @param autor  autor de la letra (puede ser {@code null} si se desconoce)
     */
    public PiezaMusical(String titulo, TipoPieza tipo, Persona autor) {
        setTitulo(titulo);
        this.tipo = requireNonNull(tipo, "tipo");
        this.autor = autor;
    }

    public String getTitulo() { return titulo; }

    public void setTitulo(String titulo) {
        requireNonNull(titulo, "título");
        if (titulo.isBlank()) {
            throw new IllegalArgumentException("El título no puede estar vacío");
        }
        this.titulo = titulo.trim();
    }

    public TipoPieza getTipo() { return tipo; }

    public String getLetra() { return letra; }

    public void setLetra(String letra) { this.letra = letra; }

    public Persona getAutor() { return autor; }

    public void setAutor(Persona autor) { this.autor = autor; }

    public String getMusica() { return musica; }

    public void setMusica(String musica) { this.musica = musica; }

    public String getEstribillo() { return estribillo; }

    public void setEstribillo(String estribillo) { this.estribillo = estribillo; }

    public boolean isTienePremio() { return tienePremio; }

    public String getDetallePremio() { return detallePremio; }

    /**
     * Concede un premio a la pieza (p. ej. «Mejor pasodoble»).
     *
     * @param detalle descripción del premio
     */
    public void otorgarPremio(String detalle) {
        if (detalle == null || detalle.isBlank()) {
            throw new IllegalArgumentException("Indica el premio concedido");
        }
        this.tienePremio = true;
        this.detallePremio = detalle.trim();
    }

    /** Retira el premio concedido. */
    public void retirarPremio() {
        this.tienePremio = false;
        this.detallePremio = null;
    }
}
