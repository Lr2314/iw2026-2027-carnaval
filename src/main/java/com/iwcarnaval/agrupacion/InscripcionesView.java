package com.iwcarnaval.agrupacion;

import com.iwcarnaval.common.BusinessException;
import com.iwcarnaval.edicion.EdicionResumen;
import com.iwcarnaval.edicion.EdicionService;
import com.iwcarnaval.gestion.PaginaGestion;
import com.iwcarnaval.views.Avisos;
import com.iwcarnaval.views.Etiquetas;
import com.iwcarnaval.views.Iconos;
import com.vaadin.flow.component.UI;
import com.vaadin.flow.component.button.Button;
import com.vaadin.flow.component.button.ButtonVariant;
import com.vaadin.flow.component.combobox.ComboBox;
import com.vaadin.flow.component.grid.Grid;
import com.vaadin.flow.component.orderedlayout.FlexComponent;
import com.vaadin.flow.component.orderedlayout.HorizontalLayout;
import com.vaadin.flow.component.select.Select;
import com.vaadin.flow.router.PageTitle;
import com.vaadin.flow.router.Route;
import com.vaadin.flow.spring.security.AuthenticationContext;
import jakarta.annotation.security.RolesAllowed;

import java.util.List;
import java.util.Optional;

/**
 * Inscripciones de una edición. Los administradores abren la inscripción de cualquier agrupación; el
 * responsable de una agrupación solo ve y gestiona la suya. El detalle (entidad, figuras, componentes,
 * documentación y comprobación de las bases) está en {@link InscripcionDetalleView}.
 */
@Route("gestion/inscripciones")
@PageTitle("Inscripciones | Gestión del concurso")
@RolesAllowed({"MUNICIPAL", "AGRUPACION"})
public class InscripcionesView extends PaginaGestion {

    private final InscripcionService inscripciones;
    private final Select<EdicionResumen> edicion = new Select<>();
    private final ComboBox<AgrupacionResumen> agrupacion = new ComboBox<>("Agrupación");
    private final Grid<InscripcionResumen> grid = new Grid<>();
    private final Optional<AgrupacionResumen> propia;   // vacía para los administradores

    public InscripcionesView(InscripcionService inscripciones, AgrupacionService agrupaciones,
                             EdicionService ediciones, AuthenticationContext authentication) {
        super("Inscripciones", "Abre la inscripción de una agrupación en una edición y complétala hasta cumplir las bases.");
        this.inscripciones = inscripciones;
        this.propia = authentication.hasRole("MUNICIPAL") ? Optional.empty()
                : authentication.getPrincipalName().flatMap(agrupaciones::deResponsable);

        edicion.setLabel("Edición");
        edicion.setItemLabelGenerator(e -> String.valueOf(e.anio()) + (e.cerrada() ? " (cerrada)" : ""));
        List<EdicionResumen> todas = ediciones.listar();
        edicion.setItems(todas);
        edicion.addValueChangeListener(e -> refrescar());

        agrupacion.setItems(propia.isPresent() ? List.of(propia.get()) : agrupaciones.listar());
        agrupacion.setItemLabelGenerator(a -> a.nombre() + " (" + Etiquetas.modalidad(a.modalidad()) + ")");
        propia.ifPresent(agrupacion::setValue);
        agrupacion.setReadOnly(propia.isPresent());
        agrupacion.setWidth("22em");

        Button abrir = new Button("Abrir inscripción", e -> abrirInscripcion());
        abrir.addThemeVariants(ButtonVariant.PRIMARY);

        grid.addColumn(InscripcionResumen::nombre).setHeader("Agrupación").setSortable(true);
        grid.addColumn(i -> Etiquetas.modalidad(i.modalidad())).setHeader("Modalidad");
        grid.addComponentColumn(i -> estado(i.estado())).setHeader("Estado");
        grid.addColumn(i -> Etiquetas.euros(i.fianza())).setHeader("Fianza");
        grid.addColumn(InscripcionResumen::numeroComponentes).setHeader("Componentes");
        grid.addComponentColumn(i -> i.tienePremio()
                ? new com.vaadin.flow.component.html.Span(Iconos.de("award"),
                        new com.vaadin.flow.component.html.Span(i.detallePremio()))
                : new com.vaadin.flow.component.html.Span("")).setHeader("Premio");
        grid.addComponentColumn(i -> new Button("Abrir", Iconos.de("arrow-right"),
                e -> UI.getCurrent().navigate(InscripcionDetalleView.class, i.id().toString()))).setHeader("");

        HorizontalLayout barra = new HorizontalLayout(edicion, agrupacion, abrir);
        barra.setAlignItems(FlexComponent.Alignment.BASELINE);
        add(tarjeta("Nueva inscripción", barra), tarjeta("Inscripciones de la edición", grid));
        if (propia.isEmpty() && authentication.hasRole("AGRUPACION")) {
            Avisos.error("Tu cuenta todavía no tiene ninguna agrupación asignada. Contacta con la organización.");
        }
        todas.stream().filter(e -> !e.cerrada()).findFirst().or(() -> todas.stream().findFirst())
                .ifPresent(edicion::setValue);
    }

    private void abrirInscripcion() {
        if (edicion.getValue() == null || agrupacion.getValue() == null) {
            Avisos.error("Elige la edición y la agrupación");
            return;
        }
        try {
            InscripcionResumen nueva = inscripciones.inscribir(agrupacion.getValue().id(), edicion.getValue().id());
            Avisos.exito("Inscripción abierta. Fianza: " + Etiquetas.euros(nueva.fianza()));
            UI.getCurrent().navigate(InscripcionDetalleView.class, nueva.id().toString());
        } catch (BusinessException e) {
            Avisos.error(e.getMessage());
        }
    }

    private void refrescar() {
        if (edicion.getValue() == null) {
            return;
        }
        List<InscripcionResumen> todas = inscripciones.deEdicion(edicion.getValue().id());
        grid.setItems(propia.isPresent()
                ? todas.stream().filter(i -> i.agrupacionId().equals(propia.get().id())).toList()
                : todas);
    }
}
