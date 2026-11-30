package com.iwcarnaval.actuacion;

import com.iwcarnaval.agrupacion.Inscripcion;
import com.iwcarnaval.common.EntidadBase;
import com.iwcarnaval.common.Nota;
import com.iwcarnaval.edicion.BasesCoac2026;
import com.iwcarnaval.edicion.Edicion;
import com.iwcarnaval.edicion.RequisitoPieza;
import com.iwcarnaval.edicion.ReglasModalidad;
import com.iwcarnaval.edicion.Jornada;
import com.iwcarnaval.jurado.Jurado;
import jakarta.persistence.CascadeType;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.JoinTable;
import jakarta.persistence.ManyToMany;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.OneToMany;
import jakarta.persistence.Table;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.ArrayList;
import java.util.Collection;
import java.util.HashSet;
import java.util.List;
import java.util.Optional;
import java.util.Set;

import static java.util.Objects.requireNonNull;

/**
 * Entidad: la salida al escenario de una agrupación en una jornada.
 *
 * <p>Reúne las reglas que solo dependen de sus propios datos:</p>
 * <ul>
 *   <li>jornada e inscripción deben ser de la misma edición;</li>
 *   <li>solo actúan las inscripciones presentadas y completas;</li>
 *   <li>el tiempo en escena (montaje más actuación) no supera el máximo de las bases;</li>
 *   <li>cada miembro del jurado puntúa una sola vez cada actuación;</li>
 *   <li>con la edición cerrada nada cambia.</li>
 * </ul>
 *
 * <p>La regla «una agrupación no actúa dos veces en la misma jornada» necesita consultar a otras
 * actuaciones, así que la comprueba el servicio ({@code SorteoService}).</p>
 */
@Entity
@Table(name = "actuaciones")
public class Actuacion extends EntidadBase {

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "jornada_id")
    private Jornada jornada;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "inscripcion_id")
    private Inscripcion inscripcion;

    /** Orden de salida dentro de la jornada, asignado por el sorteo (nulo hasta entonces). */
    @Column(name = "orden_actuacion")
    private Integer ordenActuacion;

    /** Minutos de montaje en escena. */
    private Integer minutosMontaje;

    /** Minutos de actuación. */
    private Integer minutosActuacion;

    @ManyToMany
    @JoinTable(name = "actuacion_piezas",
            joinColumns = @JoinColumn(name = "actuacion_id"),
            inverseJoinColumns = @JoinColumn(name = "pieza_id"))
    private final Set<PiezaMusical> piezas = new HashSet<>();

    @OneToMany(mappedBy = "actuacion", cascade = CascadeType.ALL, orphanRemoval = true)
    private final List<PuntuacionJurado> puntuaciones = new ArrayList<>();

    /** Constructor para JPA. */
    protected Actuacion() {
    }

    /**
     * @param jornada     jornada en la que actúa
     * @param inscripcion inscripción de la agrupación que actúa
     * @throws ActuacionException si las ediciones no coinciden o la inscripción no está confirmada
     */
    public Actuacion(Jornada jornada, Inscripcion inscripcion) {
        this.jornada = requireNonNull(jornada, "jornada");
        this.inscripcion = requireNonNull(inscripcion, "inscripción");
        jornada.getEdicion().asegurarAbierta();
        if (!jornada.getEdicion().equals(inscripcion.getEdicion())) {
            throw ActuacionException.edicionIncoherente();
        }
        if (!inscripcion.isInscrita()) {
            throw ActuacionException.inscripcionNoPresentada(inscripcion.getNombreEnEdicion());
        }
    }

    public Jornada getJornada() { return jornada; }

    public Inscripcion getInscripcion() { return inscripcion; }

    /** @return la edición a la que pertenece (a través de la jornada) */
    public Edicion getEdicion() { return jornada.getEdicion(); }

    /** @return orden de salida, o vacío si aún no se ha sorteado */
    public Optional<Integer> getOrdenActuacion() { return Optional.ofNullable(ordenActuacion); }

    /**
     * Fija el orden de salida (lo hace el sorteo).
     *
     * @param orden posición, a partir de 1
     * @throws ActuacionException si el orden no es positivo
     */
    public void asignarOrden(int orden) {
        getEdicion().asegurarAbierta();
        if (orden < 1) {
            throw ActuacionException.ordenInvalido(orden);
        }
        this.ordenActuacion = orden;
    }

    public Optional<Integer> getMinutosMontaje() { return Optional.ofNullable(minutosMontaje); }

    public Optional<Integer> getMinutosActuacion() { return Optional.ofNullable(minutosActuacion); }

    /**
     * Registra el tiempo en escena. El total (montaje más actuación) no puede superar el máximo de las bases.
     *
     * @param montaje   minutos de montaje
     * @param actuacion minutos de actuación
     * @throws ActuacionException si algún valor es negativo o el total supera el máximo
     */
    public void registrarTiempos(int montaje, int actuacion) {
        getEdicion().asegurarAbierta();
        if (montaje < 0 || actuacion <= 0) {
            throw ActuacionException.tiempoInvalido();
        }
        if (montaje + actuacion > BasesCoac2026.MAX_MINUTOS_ESCENA) {
            throw ActuacionException.tiempoExcedido(montaje + actuacion, BasesCoac2026.MAX_MINUTOS_ESCENA);
        }
        this.minutosMontaje = montaje;
        this.minutosActuacion = actuacion;
    }

    /**
     * Comprueba el repertorio contra la estructura que exigen las bases.
     *
     * @param reglas condiciones de la modalidad de la agrupación
     * @return lo que falta (vacío si el repertorio está completo)
     */
    public List<String> faltantesRepertorio(ReglasModalidad reglas) {
        List<String> faltantes = new ArrayList<>();
        for (RequisitoPieza requisito : reglas.repertorio()) {
            long presentes = piezas.stream().filter(p -> requisito.admitidos().contains(p.getTipo())).count();
            if (presentes < requisito.cantidad()) {
                faltantes.add("faltan " + (requisito.cantidad() - presentes) + " pieza(s): "
                        + requisito.admitidos().stream().map(t -> t.name().toLowerCase().replace('_', ' '))
                        .sorted().reduce((a, b) -> a + " o " + b).orElse(""));
            }
        }
        return faltantes;
    }

    /**
     * Piezas que admiten las bases de un mismo tipo.
     *
     * @param pieza  pieza que se quiere añadir
     * @param reglas condiciones de la modalidad
     * @return {@code true} si todavía cabe otra pieza de ese tipo
     */
    public boolean admitePieza(PiezaMusical pieza, ReglasModalidad reglas) {
        long mismas = piezas.stream().filter(p -> p.getTipo() == pieza.getTipo()).count();
        int cupo = reglas.repertorio().stream().filter(r -> r.admitidos().contains(pieza.getTipo()))
                .mapToInt(RequisitoPieza::cantidad).sum();
        return mismas < cupo;
    }

    /** @return copia del conjunto de piezas que interpreta */
    public Set<PiezaMusical> getPiezas() { return Set.copyOf(piezas); }

    /**
     * Añade una pieza al repertorio de la actuación.
     *
     * @param pieza pieza que se interpreta
     */
    public void agregarPieza(PiezaMusical pieza) {
        getEdicion().asegurarAbierta();
        piezas.add(requireNonNull(pieza, "pieza"));
    }

    /** @return copia de la lista de puntuaciones recibidas */
    public List<PuntuacionJurado> getPuntuaciones() { return List.copyOf(puntuaciones); }

    /**
     * Un miembro del jurado puntúa la actuación.
     *
     * @param jurado        quien puntúa
     * @param nota          nota ya validada (objeto valor {@link Nota})
     * @param observaciones comentarios opcionales
     * @return la puntuación registrada
     * @throws ActuacionException si ese jurado ya había puntuado
     */
    public PuntuacionJurado puntuar(Jurado jurado, Nota nota, String observaciones) {
        getEdicion().asegurarAbierta();
        boolean yaPunto = puntuaciones.stream().anyMatch(p -> p.getJurado().equals(jurado));
        if (yaPunto) {
            throw ActuacionException.juradoYaPuntuo(jurado.getPersona().nombreCompleto());
        }
        PuntuacionJurado puntuacion = new PuntuacionJurado(this, jurado, nota, observaciones);
        puntuaciones.add(puntuacion);
        return puntuacion;
    }

    /**
     * Dato derivado: se <b>calcula al pedirlo</b> y no se guarda, porque es barato y no
     * necesita conservar un valor histórico distinto del que resulta de las notas.
     *
     * <p><b>Supuesto a confirmar:</b> la puntuación total es la <i>media</i> de las notas del jurado.</p>
     *
     * @return la media de las notas, o vacío si aún nadie ha puntuado
     */
    public Optional<Nota> getPuntuacionTotal() {
        if (puntuaciones.isEmpty()) {
            return Optional.empty();
        }
        BigDecimal suma = puntuaciones.stream()
                .map(p -> p.getNota().valor())
                .reduce(BigDecimal.ZERO, BigDecimal::add);
        return Optional.of(new Nota(suma.divide(BigDecimal.valueOf(puntuaciones.size()), 2, RoundingMode.HALF_UP)));
    }
}
