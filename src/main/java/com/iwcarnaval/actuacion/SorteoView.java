package com.iwcarnaval.actuacion;

import com.iwcarnaval.agrupacion.EstadoInscripcion;
import com.iwcarnaval.agrupacion.InscripcionResumen;
import com.iwcarnaval.agrupacion.InscripcionService;
import com.iwcarnaval.common.BusinessException;
import com.iwcarnaval.edicion.EdicionResumen;
import com.iwcarnaval.edicion.EdicionService;
import com.iwcarnaval.edicion.JornadaResumen;
import com.iwcarnaval.gestion.PaginaGestion;
import com.iwcarnaval.views.Avisos;
import com.iwcarnaval.views.Etiquetas;
import com.iwcarnaval.views.Iconos;
import com.vaadin.flow.component.button.Button;
import com.vaadin.flow.component.button.ButtonVariant;
import com.vaadin.flow.component.combobox.ComboBox;
import com.vaadin.flow.component.dialog.Dialog;
import com.vaadin.flow.component.grid.Grid;
import com.vaadin.flow.component.html.Span;
import com.vaadin.flow.component.orderedlayout.FlexComponent;
import com.vaadin.flow.component.orderedlayout.HorizontalLayout;
import com.vaadin.flow.component.select.Select;
import com.vaadin.flow.component.textfield.IntegerField;
import com.vaadin.flow.router.PageTitle;
import com.vaadin.flow.router.Route;
import jakarta.annotation.security.RolesAllowed;

import java.util.List;

/**
 * Sorteo y programación: incluir agrupaciones inscritas en una jornada, registrar su tiempo en escena
 * (máximo 45 minutos entre montaje y actuación) y sortear el orden de actuación.
 */
@Route("gestion/sorteo")
@PageTitle("Sorteo y programación | Gestión del concurso")
@RolesAllowed("MUNICIPAL")
public class SorteoView extends PaginaGestion {

    private final SorteoService sorteo;
    private final EdicionService ediciones;
    private final InscripcionService inscripciones;
    private final Select<EdicionResumen> edicion = new Select<>();
    private final Select<JornadaResumen> jornada = new Select<>();
    private final ComboBox<InscripcionResumen> candidata = new ComboBox<>("Agrupación inscrita");
    private final Grid<ActuacionResumen> grid = new Grid<>();

    public SorteoView(SorteoService sorteo, EdicionService ediciones, InscripcionService inscripciones) {
        super("Sorteo y programación",
                "Solo pueden programarse agrupaciones con la inscripción presentada y completa.");
        this.sorteo = sorteo;
        this.ediciones = ediciones;
        this.inscripciones = inscripciones;

        edicion.setLabel("Edición");
        edicion.setItemLabelGenerator(e -> String.valueOf(e.anio()));
        edicion.setItems(ediciones.listar().stream().filter(e -> !e.cerrada()).toList());
        edicion.addValueChangeListener(e -> cargarEdicion());

        jornada.setLabel("Jornada");
        jornada.setItemLabelGenerator(j -> Etiquetas.fecha(j.fecha()) + ". " + Etiquetas.fase(j.fase()));
        jornada.setWidth("24em");
        jornada.addValueChangeListener(e -> refrescar());

        candidata.setItemLabelGenerator(InscripcionResumen::nombre);
        candidata.setWidth("20em");
        Button incluir = new Button("Incluir en la jornada", Iconos.de("plus"), e -> incluir());
        Button sortear = new Button("Sortear orden", Iconos.de("list-checks"), e -> sortear());
        sortear.addThemeVariants(ButtonVariant.PRIMARY);

        grid.addColumn(a -> a.orden() == null ? "-" : a.orden()).setHeader("Orden");
        grid.addColumn(ActuacionResumen::agrupacion).setHeader("Agrupación");
        grid.addColumn(a -> Etiquetas.modalidad(a.modalidad())).setHeader("Modalidad");
        grid.addColumn(a -> a.minutosMontaje() == null ? "Sin registrar"
                : a.minutosMontaje() + " + " + a.minutosActuacion() + " min").setHeader("Tiempo en escena");
        grid.addComponentColumn(a -> a.repertorioCompleto()
                ? new Span(Iconos.de("check"), new Span("Completo"))
                : repertorioPendiente(a)).setHeader("Repertorio");
        grid.addComponentColumn(a -> {
            Button tiempos = new Button("Tiempos", e -> abrirTiempos(a));
            Button quitar = new Button("Quitar", e -> ejecutar(() -> sorteo.desprogramar(a.id()), "Actuación quitada"));
            quitar.addThemeVariants(ButtonVariant.ERROR);
            return new HorizontalLayout(tiempos, quitar);
        }).setHeader("");

        HorizontalLayout selectores = new HorizontalLayout(edicion, jornada);
        HorizontalLayout acciones = new HorizontalLayout(candidata, incluir, sortear);
        acciones.setAlignItems(FlexComponent.Alignment.BASELINE);
        add(tarjeta("Jornada", selectores, acciones), tarjeta("Actuaciones de la jornada", grid));
    }

    private Span repertorioPendiente(ActuacionResumen a) {
        Span span = new Span(Iconos.de("triangle-alert"), new Span("Incompleto"));
        span.getElement().setAttribute("title", String.join("; ", a.repertorioFaltante()));
        return span;
    }

    private void abrirTiempos(ActuacionResumen a) {
        Dialog dialogo = new Dialog();
        dialogo.setHeaderTitle("Tiempo en escena de «" + a.agrupacion() + "»");
        IntegerField montaje = new IntegerField("Minutos de montaje");
        IntegerField actuacion = new IntegerField("Minutos de actuación");
        montaje.setMin(0);
        actuacion.setMin(1);
        if (a.minutosMontaje() != null) {
            montaje.setValue(a.minutosMontaje());
            actuacion.setValue(a.minutosActuacion());
        }
        dialogo.add(new HorizontalLayout(montaje, actuacion));
        dialogo.add(new Span("El máximo permitido en escena es de 45 minutos, incluyendo el montaje."));
        Button guardar = new Button("Guardar", e -> {
            if (montaje.getValue() == null || actuacion.getValue() == null) {
                Avisos.error("Indica los dos tiempos");
                return;
            }
            try {
                sorteo.registrarTiempos(a.id(), montaje.getValue(), actuacion.getValue());
                dialogo.close();
                Avisos.exito("Tiempos registrados");
                refrescar();
            } catch (BusinessException ex) {
                Avisos.error(ex.getMessage());
            }
        });
        guardar.addThemeVariants(ButtonVariant.PRIMARY);
        dialogo.getFooter().add(new Button("Cancelar", e -> dialogo.close()), guardar);
        dialogo.open();
    }

    private void cargarEdicion() {
        EdicionResumen e = edicion.getValue();
        if (e == null) {
            return;
        }
        jornada.setItems(ediciones.jornadasDe(e.id()));
        candidata.setItems(inscripciones.deEdicion(e.id()).stream()
                .filter(i -> i.estado() == EstadoInscripcion.INSCRITA).toList());
        grid.setItems(List.of());
    }

    private void incluir() {
        if (jornada.getValue() == null || candidata.getValue() == null) {
            Avisos.error("Elige la jornada y la agrupación");
            return;
        }
        ejecutar(() -> sorteo.programar(jornada.getValue().id(), candidata.getValue().id()), "Agrupación incluida");
    }

    private void sortear() {
        if (jornada.getValue() == null) {
            Avisos.error("Elige la jornada");
            return;
        }
        ejecutar(() -> sorteo.sortear(jornada.getValue().id()), "Orden sorteado");
    }

    private void ejecutar(Runnable operacion, String exito) {
        try {
            operacion.run();
            Avisos.exito(exito);
            refrescar();
        } catch (BusinessException e) {
            Avisos.error(e.getMessage());
        }
    }

    private void refrescar() {
        grid.setItems(jornada.getValue() == null ? List.of() : sorteo.deJornada(jornada.getValue().id()));
    }
}
