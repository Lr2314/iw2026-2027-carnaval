package com.iwcarnaval.agrupacion;

import com.iwcarnaval.common.EntidadBase;
import com.iwcarnaval.edicion.BasesCoac2026;
import com.iwcarnaval.edicion.Edicion;
import com.iwcarnaval.edicion.ReglasModalidad;
import jakarta.persistence.CascadeType;
import jakarta.persistence.Column;
import jakarta.persistence.Embedded;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.FetchType;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.JoinTable;
import jakarta.persistence.ManyToMany;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.OneToMany;
import jakarta.persistence.Table;
import jakarta.persistence.UniqueConstraint;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;

import static java.util.Objects.requireNonNull;

/**
 * Entidad: la participación de una agrupación en una edición del concurso.
 *
 * <p>Reúne los datos que cambian de un año a otro: entidad que presenta, figuras obligatorias, autoría,
 * componentes, documentación, estado y premio. La relación entre edición y agrupación tiene datos propios
 * y puede repetirse en el tiempo, por eso es una entidad y no una simple asociación.</p>
 *
 * <p>{@code nombreEnEdicion} y {@code fianza} se <b>congelan</b> al inscribir: conservan el valor con el que
 * concursó la agrupación aunque luego cambie de nombre o cambien las bases.</p>
 *
 * <p>Estados: {@code BORRADOR --presentar()--> INSCRITA --solicitarSubsanacion()--> SUBSANACION_PENDIENTE
 * --presentar()--> INSCRITA}; desde cualquiera, {@code comunicarBaja()} lleva a {@code BAJA_COMUNICADA}.
 * Los datos solo se editan en {@code BORRADOR} y {@code SUBSANACION_PENDIENTE}.</p>
 */
@Entity
@Table(name = "inscripciones",
        uniqueConstraints = @UniqueConstraint(columnNames = {"edicion_id", "agrupacion_id"}))
public class Inscripcion extends EntidadBase {

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "edicion_id")
    private Edicion edicion;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "agrupacion_id")
    private Agrupacion agrupacion;

    @Column(nullable = false)
    private String nombreEnEdicion;

    @Column(nullable = false)
    private LocalDate fechaInscripcion;

    @Column(nullable = false, precision = 10, scale = 2)
    private BigDecimal fianza;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private EstadoInscripcion estado;

    @Column(length = 1000)
    private String motivoSubsanacion;

    @Embedded
    private EntidadPresentadora entidad = EntidadPresentadora.vacia();

    @Embedded
    private DocumentacionInscripcion documentacion = DocumentacionInscripcion.vacia();

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "representante_legal_id")
    private Persona representanteLegal;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "portavoz_id")
    private Persona portavoz;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "direccion_musical_id")
    private Persona direccionMusical;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "direccion_escenica_id")
    private Persona direccionEscenica;

    @ManyToMany
    @JoinTable(name = "inscripcion_autores_letra",
            joinColumns = @JoinColumn(name = "inscripcion_id"), inverseJoinColumns = @JoinColumn(name = "persona_id"))
    private final Set<Persona> autoresLetra = new HashSet<>();

    @ManyToMany
    @JoinTable(name = "inscripcion_autores_musica",
            joinColumns = @JoinColumn(name = "inscripcion_id"), inverseJoinColumns = @JoinColumn(name = "persona_id"))
    private final Set<Persona> autoresMusica = new HashSet<>();

    @OneToMany(mappedBy = "inscripcion", cascade = CascadeType.ALL, orphanRemoval = true)
    private final List<Componente> componentes = new ArrayList<>();

    @Column(nullable = false)
    private boolean tienePremio;

    private String detallePremio;

    /** Constructor para JPA. */
    protected Inscripcion() {
    }

    /**
     * Crea una inscripción en estado borrador.
     *
     * @param edicion    edición en la que se inscribe
     * @param agrupacion agrupación que se inscribe
     * @param fianza     importe de la fianza que fijan las bases para su modalidad
     * @param hoy        fecha de la inscripción, que debe caer dentro del plazo
     * @throws com.iwcarnaval.edicion.EdicionCerradaException si la edición está cerrada
     * @throws com.iwcarnaval.edicion.PlazoCerradoException   si la fecha queda fuera del plazo
     */
    public Inscripcion(Edicion edicion, Agrupacion agrupacion, BigDecimal fianza, LocalDate hoy) {
        this.edicion = requireNonNull(edicion, "edición");
        this.agrupacion = requireNonNull(agrupacion, "agrupación");
        requireNonNull(fianza, "fianza");
        if (fianza.signum() < 0) {
            throw new IllegalArgumentException("La fianza no puede ser negativa");
        }
        edicion.asegurarAdmiteInscripciones(requireNonNull(hoy, "fecha"));
        this.fianza = fianza;
        this.fechaInscripcion = hoy;
        this.nombreEnEdicion = agrupacion.getNombre();
        this.estado = EstadoInscripcion.BORRADOR;
    }

    // ------------------------------------------------------------------ consulta

    public Edicion getEdicion() { return edicion; }

    public Agrupacion getAgrupacion() { return agrupacion; }

    public String getNombreEnEdicion() { return nombreEnEdicion; }

    public LocalDate getFechaInscripcion() { return fechaInscripcion; }

    public BigDecimal getFianza() { return fianza; }

    public EstadoInscripcion getEstado() { return estado; }

    public String getMotivoSubsanacion() { return motivoSubsanacion; }

    public EntidadPresentadora getEntidad() { return entidad; }

    public DocumentacionInscripcion getDocumentacion() { return documentacion; }

    public Persona getRepresentanteLegal() { return representanteLegal; }

    public Persona getPortavoz() { return portavoz; }

    public Persona getDireccionMusical() { return direccionMusical; }

    public Persona getDireccionEscenica() { return direccionEscenica; }

    /** @return copia inmutable de los autores de la letra */
    public Set<Persona> getAutoresLetra() { return Set.copyOf(autoresLetra); }

    /** @return copia inmutable de los autores de la música */
    public Set<Persona> getAutoresMusica() { return Set.copyOf(autoresMusica); }

    /** @return copia de la lista de componentes: nadie se salta las reglas */
    public List<Componente> getComponentes() { return List.copyOf(componentes); }

    public boolean isTienePremio() { return tienePremio; }

    public String getDetallePremio() { return detallePremio; }

    /** @return {@code true} si la agrupación no se ha dado de baja */
    public boolean isActiva() { return estado != EstadoInscripcion.BAJA_COMUNICADA; }

    /** @return {@code true} si está presentada y completa: la agrupación puede actuar */
    public boolean isInscrita() { return estado == EstadoInscripcion.INSCRITA; }

    /** @return {@code true} si los datos pueden modificarse */
    public boolean isEditable() {
        return !edicion.isCerrada()
                && (estado == EstadoInscripcion.BORRADOR || estado == EstadoInscripcion.SUBSANACION_PENDIENTE);
    }

    // ------------------------------------------------------------------ edición de datos

    /**
     * Comprueba que los datos pueden modificarse.
     *
     * @throws InscripcionException si la inscripción está presentada o dada de baja
     */
    private void asegurarEditable() {
        edicion.asegurarAbierta();
        if (!isEditable()) {
            throw InscripcionException.estadoNoPermitido("modificar los datos de", estado);
        }
    }

    public void setEntidad(EntidadPresentadora entidad) {
        asegurarEditable();
        this.entidad = requireNonNull(entidad, "entidad");
    }

    public void setDocumentacion(DocumentacionInscripcion documentacion) {
        asegurarEditable();
        this.documentacion = requireNonNull(documentacion, "documentación");
    }

    /**
     * Registra la entrega del proyecto de escenografía. Es posible hasta con la inscripción presentada,
     * pero la entrega debe ser anterior al límite de 30 días naturales antes de la primera actuación.
     *
     * @param entrega           día de la entrega
     * @param primeraActuacion  fecha de la primera actuación de la agrupación, o {@code null} si aún no está programada
     * @throws InscripcionException si la entrega es posterior al límite
     */
    public void registrarProyecto(LocalDate entrega, LocalDate primeraActuacion) {
        edicion.asegurarAbierta();
        if (!isActiva()) {
            throw InscripcionException.estadoNoPermitido("registrar el proyecto de", estado);
        }
        requireNonNull(entrega, "fecha de entrega");
        comprobarProyectoEntregadoEl(entrega, primeraActuacion);
        this.documentacion = documentacion.conProyecto(entrega);
    }

    /**
     * Comprueba que el proyecto entregado (si lo hay) cumple el plazo respecto a una fecha de actuación.
     *
     * @param actuacion fecha de la actuación
     * @throws InscripcionException si se entregó con menos de 30 días de antelación
     */
    public void comprobarProyectoAntesDe(LocalDate actuacion) {
        LocalDate entrega = documentacion.proyectoEscenografiaEntregado();
        if (entrega != null) {
            comprobarProyectoEntregadoEl(entrega, actuacion);
        }
    }

    private static void comprobarProyectoEntregadoEl(LocalDate entrega, LocalDate actuacion) {
        if (actuacion != null) {
            LocalDate limite = fechaLimiteProyecto(actuacion);
            if (entrega.isAfter(limite)) {
                throw InscripcionException.proyectoFueraDePlazo(limite);
            }
        }
    }

    /**
     * @param primeraActuacion fecha de la primera actuación
     * @return último día para entregar el proyecto de escenografía
     */
    public static LocalDate fechaLimiteProyecto(LocalDate primeraActuacion) {
        return primeraActuacion.minusDays(BasesCoac2026.DIAS_ANTELACION_PROYECTO);
    }

    public void setRepresentanteLegal(Persona persona) { asegurarEditable(); this.representanteLegal = persona; }

    public void setPortavoz(Persona persona) { asegurarEditable(); this.portavoz = persona; }

    public void setDireccionMusical(Persona persona) { asegurarEditable(); this.direccionMusical = persona; }

    public void setDireccionEscenica(Persona persona) { asegurarEditable(); this.direccionEscenica = persona; }

    /**
     * Sustituye los autores de la letra.
     *
     * @param autores personas autoras (al menos una para poder presentar la inscripción)
     */
    public void setAutoresLetra(Set<Persona> autores) {
        asegurarEditable();
        autoresLetra.clear();
        autoresLetra.addAll(autores);
    }

    /**
     * Sustituye los autores de la música.
     *
     * @param autores personas autoras (al menos una para poder presentar la inscripción)
     */
    public void setAutoresMusica(Set<Persona> autores) {
        asegurarEditable();
        autoresMusica.clear();
        autoresMusica.addAll(autores);
    }

    /**
     * Comprueba si cabe un componente más de ese rol según las bases. Se llama antes de crearlo.
     *
     * @param rol     papel del nuevo componente
     * @param reglas  condiciones de la modalidad
     * @throws InscripcionException si se superaría el máximo de intérpretes o el total del teatro
     */
    public void asegurarCupo(RolComponente rol, ReglasModalidad reglas) {
        if (rol == RolComponente.INTERPRETE && contar(RolComponente.INTERPRETE) >= reglas.maxComponentes()) {
            throw InscripcionException.limiteSuperado("Esta modalidad admite como máximo "
                    + reglas.maxComponentes() + " componentes");
        }
        if (componentes.size() >= reglas.maxTeatro()) {
            throw InscripcionException.limiteSuperado("Se supera el máximo de " + reglas.maxTeatro()
                    + " personas con acceso al teatro");
        }
    }

    /**
     * Añade un componente. Es de ámbito de paquete: lo llama el constructor de {@link Componente}.
     */
    void agregarComponente(Componente componente) {
        asegurarEditable();
        boolean repetido = componentes.stream()
                .anyMatch(c -> c.getPersona().equals(componente.getPersona()));
        if (repetido) {
            throw InscripcionException.componenteDuplicado(componente.getPersona().nombreCompleto());
        }
        componentes.add(componente);
    }

    /**
     * Quita un componente de la inscripción.
     *
     * @param componente componente a eliminar
     */
    public void quitarComponente(Componente componente) {
        asegurarEditable();
        componentes.remove(componente);
    }

    // ------------------------------------------------------------------ bases del concurso

    /**
     * Comprueba la inscripción contra las bases y devuelve <b>todos</b> los incumplimientos, no solo el primero,
     * para poder mostrar una lista de comprobación completa.
     *
     * @param reglas condiciones de la modalidad de la agrupación
     * @return lista de incumplimientos (vacía si todo está correcto)
     */
    public List<String> problemas(ReglasModalidad reglas) {
        List<String> problemas = new ArrayList<>();
        if (!entidad.completa()) {
            problemas.add("Faltan el nombre y el CIF/DNI de la entidad que presenta la agrupación");
        }
        if (!entidad.estatutosPresentados()) {
            problemas.add("La entidad no ha presentado sus estatutos");
        }
        if (representanteLegal == null) problemas.add("Falta el representante legal");
        if (portavoz == null) problemas.add("Falta el portavoz de la agrupación");
        if (direccionMusical == null) problemas.add("Falta la dirección musical");
        if (direccionEscenica == null) problemas.add("Falta la dirección escénica");
        if (autoresLetra.isEmpty()) problemas.add("Falta la autoría de la letra");
        if (autoresMusica.isEmpty()) problemas.add("Falta la autoría de la música");
        if (!documentacion.hojaInscripcionFirmada()) problemas.add("Falta la hoja de inscripción firmada");
        if (!documentacion.boletinInscripcion()) problemas.add("Falta el boletín de inscripción");
        if (!documentacion.resguardoFianza()) problemas.add("Falta el resguardo de la fianza");

        long interpretes = contar(RolComponente.INTERPRETE);
        if (interpretes < reglas.minComponentes()) {
            problemas.add("Hay " + interpretes + " componentes y el mínimo es " + reglas.minComponentes());
        }
        if (interpretes > reglas.maxComponentes()) {
            problemas.add("Hay " + interpretes + " componentes y el máximo es " + reglas.maxComponentes());
        }
        if (componentes.size() > reglas.maxTeatro()) {
            problemas.add("Se supera el máximo de " + reglas.maxTeatro() + " personas con acceso al teatro");
        }
        if (reglas.minCuerdasVoz() > 0) {
            long cuerdas = componentes.stream()
                    .filter(c -> c.getRol() == RolComponente.INTERPRETE && c.getCuerdaVoz() != null)
                    .map(Componente::getCuerdaVoz).distinct().count();
            if (cuerdas < reglas.minCuerdasVoz()) {
                problemas.add("Se necesitan al menos " + reglas.minCuerdasVoz() + " cuerdas de voz y hay " + cuerdas);
            }
        }
        Set<Instrumento> presentes = componentes.stream()
                .map(Componente::getInstrumento).filter(i -> i != null).collect(Collectors.toSet());
        for (Instrumento obligatorio : reglas.instrumentosObligatorios()) {
            if (!presentes.contains(obligatorio)) {
                problemas.add("Falta el instrumento obligatorio: " + obligatorio.name().toLowerCase().replace('_', ' '));
            }
        }
        return problemas;
    }

    /**
     * Presenta la inscripción: si cumple todas las bases pasa a {@code INSCRITA}.
     *
     * @param reglas condiciones de la modalidad
     * @throws InscripcionException con la lista completa de incumplimientos si falta algo
     */
    public void presentar(ReglasModalidad reglas) {
        asegurarEditable();
        List<String> problemas = problemas(reglas);
        if (!problemas.isEmpty()) {
            throw InscripcionException.incompleta(problemas);
        }
        this.motivoSubsanacion = null;
        this.estado = EstadoInscripcion.INSCRITA;
    }

    /**
     * La organización pide corregir algo: la inscripción vuelve a ser editable.
     *
     * @param motivo qué hay que subsanar
     */
    public void solicitarSubsanacion(String motivo) {
        edicion.asegurarAbierta();
        if (estado != EstadoInscripcion.INSCRITA) {
            throw InscripcionException.estadoNoPermitido("pedir subsanación de", estado);
        }
        if (motivo == null || motivo.isBlank()) {
            throw new InscripcionException("Indica qué hay que subsanar");
        }
        this.motivoSubsanacion = motivo.trim();
        this.estado = EstadoInscripcion.SUBSANACION_PENDIENTE;
    }

    /**
     * La agrupación comunica su baja del concurso (estado final).
     *
     * @throws InscripcionException si ya estaba de baja
     */
    public void comunicarBaja() {
        edicion.asegurarAbierta();
        if (estado == EstadoInscripcion.BAJA_COMUNICADA) {
            throw InscripcionException.estadoNoPermitido("dar de baja", estado);
        }
        this.estado = EstadoInscripcion.BAJA_COMUNICADA;
    }

    /**
     * Registra el cobro de la fianza: el resguardo queda como recibido.
     *
     * @throws InscripcionException si la inscripción está de baja
     */
    public void registrarResguardoFianza() {
        edicion.asegurarAbierta();
        if (!isActiva()) {
            throw InscripcionException.estadoNoPermitido("cobrar la fianza de", estado);
        }
        this.documentacion = documentacion.conResguardoFianza();
    }

    // ------------------------------------------------------------------ premio

    /**
     * Concede un premio a la agrupación en esta edición. Solo con la edición abierta.
     *
     * @param detalle premio concedido, p. ej. «1er Premio» o «Aguja de Oro»
     */
    public void otorgarPremio(String detalle) {
        edicion.asegurarAbierta();
        if (!isActiva()) {
            throw InscripcionException.estadoNoPermitido("premiar", estado);
        }
        if (detalle == null || detalle.isBlank()) {
            throw InscripcionException.premioSinDetalle();
        }
        this.tienePremio = true;
        this.detallePremio = detalle.trim();
    }

    /** Retira el premio concedido. */
    public void retirarPremio() {
        edicion.asegurarAbierta();
        this.tienePremio = false;
        this.detallePremio = null;
    }

    private long contar(RolComponente rol) {
        return componentes.stream().filter(c -> c.getRol() == rol).count();
    }
}
