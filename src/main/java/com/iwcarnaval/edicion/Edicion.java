package com.iwcarnaval.edicion;

import com.iwcarnaval.common.EntidadBase;
import jakarta.persistence.AttributeOverride;
import jakarta.persistence.AttributeOverrides;
import jakarta.persistence.Column;
import jakarta.persistence.Embedded;
import jakarta.persistence.Entity;
import jakarta.persistence.Table;

import java.time.LocalDate;

import static java.util.Objects.requireNonNull;

/**
 * Entidad: una edición anual del concurso.
 *
 * <p><b>Modelo rico</b>: la edición protege sus propias reglas, que solo dependen de
 * sus datos. Una vez cerrada, su contenido «se conserva íntegro»: cualquier método que modifique
 * algo llama antes a {@link #asegurarAbierta()}.</p>
 *
 * <p>Máquina de estados: <i>abierta</i> --{@link #cerrar()}--&gt; <i>cerrada</i> (estado final).</p>
 */
@Entity
@Table(name = "ediciones")
public class Edicion extends EntidadBase {

    /** Primer año admitido (el concurso oficial es posterior). */
    static final int ANIO_MINIMO = 1900;

    @Column(nullable = false, unique = true)
    private int anio;

    @Column(length = 4000)
    private String bases;

    @Embedded
    @AttributeOverrides({
            @AttributeOverride(name = "inicio", column = @Column(name = "plazo_inicio", nullable = false)),
            @AttributeOverride(name = "fin", column = @Column(name = "plazo_fin", nullable = false))
    })
    private PlazoInscripcion plazoInscripcion;

    @Column(nullable = false)
    private boolean cerrada;

    /** Constructor para JPA. */
    protected Edicion() {
    }

    /**
     * @param anio             año de la edición (único)
     * @param bases            texto de las bases del concurso
     * @param plazoInscripcion plazo en que se admiten inscripciones
     */
    public Edicion(int anio, String bases, PlazoInscripcion plazoInscripcion) {
        if (anio < ANIO_MINIMO) {
            throw new IllegalArgumentException("Año no válido: " + anio);
        }
        this.anio = anio;
        this.bases = bases;
        this.plazoInscripcion = requireNonNull(plazoInscripcion, "plazo de inscripción");
    }

    public int getAnio() { return anio; }

    public String getBases() { return bases; }

    public PlazoInscripcion getPlazoInscripcion() { return plazoInscripcion; }

    public boolean isCerrada() { return cerrada; }

    /**
     * Cambia las bases. Solo es posible mientras la edición está abierta.
     *
     * @param bases nuevo texto
     * @throws EdicionCerradaException si la edición ya está cerrada
     */
    public void setBases(String bases) {
        asegurarAbierta();
        this.bases = bases;
    }

    /**
     * Cambia el plazo de inscripción. Solo es posible mientras la edición está abierta.
     *
     * @param plazo nuevo plazo
     * @throws EdicionCerradaException si la edición ya está cerrada
     */
    public void setPlazoInscripcion(PlazoInscripcion plazo) {
        asegurarAbierta();
        this.plazoInscripcion = requireNonNull(plazo, "plazo de inscripción");
    }

    /**
     * Indica si se ofrece la opción de inscribir agrupaciones (patrón {@code canX()} / {@code x()}).
     *
     * @param hoy fecha actual (se recibe como parámetro: la entidad no consulta el reloj)
     * @return {@code true} si la edición está abierta y {@code hoy} está dentro del plazo
     */
    public boolean admiteInscripciones(LocalDate hoy) {
        return !cerrada && plazoInscripcion.contiene(hoy);
    }

    /**
     * Comprueba que se puede inscribir en la fecha dada.
     *
     * @param hoy fecha actual
     * @throws EdicionCerradaException si la edición está cerrada
     * @throws PlazoCerradoException   si la fecha queda fuera del plazo
     */
    public void asegurarAdmiteInscripciones(LocalDate hoy) {
        asegurarAbierta();
        if (!plazoInscripcion.contiene(hoy)) {
            throw new PlazoCerradoException(anio);
        }
    }

    /**
     * Comprueba que la edición no está cerrada. Lo invocan las entidades que cuelgan de ella
     * (jornadas, inscripciones, actuaciones) antes de cambiar su estado.
     *
     * @throws EdicionCerradaException si la edición ya está cerrada
     */
    public void asegurarAbierta() {
        if (cerrada) {
            throw new EdicionCerradaException(anio);
        }
    }

    /**
     * Cierra la edición: pasa a ser de solo lectura (memoria histórica).
     *
     * @throws EdicionCerradaException si ya estaba cerrada
     */
    public void cerrar() {
        asegurarAbierta();
        this.cerrada = true;
    }
}
