package com.iwcarnaval.actuacion;

import com.iwcarnaval.common.BusinessException;
import com.iwcarnaval.edicion.EdicionResumen;
import com.iwcarnaval.edicion.EdicionService;
import com.iwcarnaval.gestion.PaginaGestion;
import com.iwcarnaval.views.Avisos;
import com.iwcarnaval.views.Etiquetas;
import com.iwcarnaval.views.Iconos;
import com.vaadin.flow.component.button.Button;
import com.vaadin.flow.component.button.ButtonVariant;
import com.vaadin.flow.component.checkbox.Checkbox;
import com.vaadin.flow.component.combobox.ComboBox;
import com.vaadin.flow.component.formlayout.FormLayout;
import com.vaadin.flow.component.grid.Grid;
import com.vaadin.flow.component.html.Span;
import com.vaadin.flow.component.orderedlayout.FlexComponent;
import com.vaadin.flow.component.orderedlayout.HorizontalLayout;
import com.vaadin.flow.component.select.Select;
import com.vaadin.flow.component.textfield.TextArea;
import com.vaadin.flow.component.textfield.TextField;
import com.vaadin.flow.data.binder.BeanValidationBinder;
import com.vaadin.flow.data.binder.ValidationException;
import com.vaadin.flow.router.PageTitle;
import com.vaadin.flow.router.Route;
import jakarta.annotation.security.RolesAllowed;

import java.util.Arrays;
import java.util.List;

/**
 * Catalogación del repertorio: alta de piezas (con estribillo y premio) y asignación a las actuaciones.
 * Las bases fijan cuántas piezas de cada tipo lleva cada modalidad.
 */
@Route("gestion/repertorio")
@PageTitle("Repertorio | Gestión del concurso")
@RolesAllowed("MUNICIPAL")
public class PiezasView extends PaginaGestion {

    private final RepertorioService repertorio;
    private final PuntuacionService actuaciones;
    private final BeanValidationBinder<PiezaForm> binder = new BeanValidationBinder<>(PiezaForm.class);
    private final Grid<PiezaResumen> grid = new Grid<>();
    private final ComboBox<ActuacionResumen> actuacion = new ComboBox<>("Actuación");
    private final ComboBox<PiezaResumen> pieza = new ComboBox<>("Pieza");

    public PiezasView(RepertorioService repertorio, PuntuacionService actuaciones, EdicionService ediciones) {
        super("Repertorio", "Catalogación de piezas con su autoría, estribillo y premios, y asignación a las actuaciones.");
        this.repertorio = repertorio;
        this.actuaciones = actuaciones;

        TextField titulo = new TextField("Título");
        Select<TipoPieza> tipo = new Select<>();
        tipo.setLabel("Tipo");
        tipo.setItems(Arrays.asList(TipoPieza.values()));
        tipo.setItemLabelGenerator(Etiquetas::tipoPieza);
        TextField autorNombre = new TextField("Nombre del autor");
        TextField autorApellidos = new TextField("Apellidos del autor");
        TextField musica = new TextField("Música");
        TextArea letra = new TextArea("Letra");
        letra.setMinHeight("10em");
        TextArea estribillo = new TextArea("Estribillo (en los cuplés)");
        Checkbox premio = new Checkbox("Pieza premiada");
        TextField detallePremio = new TextField("Premio");
        detallePremio.setEnabled(false);
        premio.addValueChangeListener(e -> detallePremio.setEnabled(e.getValue()));
        FormLayout formulario = new FormLayout(titulo, tipo, autorNombre, autorApellidos, musica);
        formulario.add(letra, 2);
        formulario.add(estribillo, 2);
        formulario.add(premio, detallePremio);

        binder.forField(titulo).bind("titulo");
        binder.forField(tipo).bind("tipo");
        binder.forField(autorNombre).bind("autorNombre");
        binder.forField(autorApellidos).bind("autorApellidos");
        binder.forField(musica).bind("musica");
        binder.forField(letra).bind("letra");
        binder.forField(estribillo).bind("estribillo");
        binder.forField(premio).bind("tienePremio");
        binder.forField(detallePremio).bind("detallePremio");

        Button crear = new Button("Catalogar pieza", Iconos.de("plus"), e -> crear());
        crear.addThemeVariants(ButtonVariant.PRIMARY);

        grid.addColumn(PiezaResumen::titulo).setHeader("Título");
        grid.addColumn(p -> Etiquetas.tipoPieza(p.tipo())).setHeader("Tipo");
        grid.addColumn(p -> p.autor() == null ? "" : p.autor()).setHeader("Autor");
        grid.addColumn(p -> p.tienePremio() ? p.detallePremio() : "").setHeader("Premio");

        List<EdicionResumen> abiertas = ediciones.listar().stream().filter(e -> !e.cerrada()).toList();
        actuacion.setItems(abiertas.stream().flatMap(e -> actuaciones.deEdicion(e.id()).stream()).toList());
        actuacion.setItemLabelGenerator(a -> a.agrupacion() + ". " + Etiquetas.fase(a.fase()) + ", " + Etiquetas.fechaCorta(a.fecha()));
        actuacion.setWidth("28em");
        pieza.setItemLabelGenerator(PiezaResumen::titulo);
        Button asignar = new Button("Asignar pieza", e -> asignar());
        HorizontalLayout asignacion = new HorizontalLayout(actuacion, pieza, asignar);
        asignacion.setAlignItems(FlexComponent.Alignment.BASELINE);
        Span ayuda = new Span("Las bases fijan la estructura: coros, presentación, 2 tangos, 2 cuplés y popurrí; "
                + "comparsas y chirigotas, presentación, 2 pasodobles, 2 cuplés y popurrí; cuartetos, parodia, 2 cuplés y tema libre o popurrí.");
        ayuda.addClassName("gestion-sub");

        add(tarjeta("Nueva pieza", formulario, crear), tarjeta("Asignar a una actuación", ayuda, asignacion),
                tarjeta("Piezas catalogadas", grid));
        refrescar();
    }

    private void crear() {
        PiezaForm form = new PiezaForm();
        try {
            binder.writeBean(form);
            repertorio.crear(form);
            Avisos.exito("Pieza catalogada");
            binder.readBean(new PiezaForm());
            refrescar();
        } catch (ValidationException e) {
            Avisos.error("Indica el título y el tipo");
        } catch (BusinessException | IllegalArgumentException e) {
            Avisos.error(e.getMessage());
        }
    }

    private void asignar() {
        if (actuacion.getValue() == null || pieza.getValue() == null) {
            Avisos.error("Elige la actuación y la pieza");
            return;
        }
        try {
            repertorio.asignarAActuacion(actuacion.getValue().id(), pieza.getValue().id());
            Avisos.exito("Pieza asignada");
            refrescar();
        } catch (BusinessException e) {
            Avisos.error(e.getMessage());
        }
    }

    private void refrescar() {
        List<PiezaResumen> todas = repertorio.buscar("");
        grid.setItems(todas);
        pieza.setItems(todas);
    }
}
