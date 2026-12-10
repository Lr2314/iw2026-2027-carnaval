package com.iwcarnaval.edicion;

import com.iwcarnaval.common.BusinessException;
import com.iwcarnaval.gestion.PaginaGestion;
import com.iwcarnaval.views.Avisos;
import com.iwcarnaval.views.Etiquetas;
import com.vaadin.flow.component.button.Button;
import com.vaadin.flow.component.button.ButtonVariant;
import com.vaadin.flow.component.confirmdialog.ConfirmDialog;
import com.vaadin.flow.component.datepicker.DatePicker;
import com.vaadin.flow.component.dialog.Dialog;
import com.vaadin.flow.component.formlayout.FormLayout;
import com.vaadin.flow.component.grid.Grid;
import com.vaadin.flow.component.orderedlayout.HorizontalLayout;
import com.vaadin.flow.component.orderedlayout.VerticalLayout;
import com.vaadin.flow.component.select.Select;
import com.vaadin.flow.component.textfield.IntegerField;
import com.vaadin.flow.component.textfield.TextArea;
import com.vaadin.flow.data.binder.BeanValidationBinder;
import com.vaadin.flow.data.binder.ValidationException;
import com.vaadin.flow.router.PageTitle;
import com.vaadin.flow.router.Route;
import jakarta.annotation.security.RolesAllowed;

import java.util.Arrays;

/** Gestión de ediciones: convocar, crear jornadas y cerrar. Solo administradores. */
@Route("gestion/ediciones")
@PageTitle("Ediciones | Gestión del concurso")
@RolesAllowed("MUNICIPAL")
public class EdicionesView extends PaginaGestion {

    private final EdicionService service;
    private final Grid<EdicionResumen> grid = new Grid<>();
    private final BeanValidationBinder<EdicionForm> binder = new BeanValidationBinder<>(EdicionForm.class);

    public EdicionesView(EdicionService service) {
        super("Ediciones", "Convoca cada edición del concurso, define su calendario y ciérrala cuando termine.");
        this.service = service;

        IntegerField anio = new IntegerField("Año");
        DatePicker inicio = new DatePicker("Inicio de inscripciones");
        DatePicker fin = new DatePicker("Fin de inscripciones");
        TextArea bases = new TextArea("Bases");
        FormLayout formulario = new FormLayout(anio, inicio, fin);
        formulario.add(bases, 3);
        binder.forField(anio).bind("anio");
        binder.forField(inicio).bind("inicioInscripcion");
        binder.forField(fin).bind("finInscripcion");
        binder.forField(bases).bind("bases");

        Button convocar = new Button("Convocar edición", e -> convocar());
        convocar.addThemeVariants(ButtonVariant.PRIMARY);

        grid.addColumn(EdicionResumen::anio).setHeader("Año");
        grid.addColumn(e -> Etiquetas.fecha(e.inicioInscripcion()) + " a " + Etiquetas.fecha(e.finInscripcion()))
                .setHeader("Plazo de inscripción");
        grid.addColumn(e -> e.cerrada() ? "Cerrada" : "Abierta").setHeader("Estado");
        grid.addComponentColumn(this::acciones).setHeader("Acciones");

        add(tarjeta("Nueva edición", formulario, convocar), tarjeta("Ediciones", grid));
        refrescar();
    }

    private HorizontalLayout acciones(EdicionResumen edicion) {
        Button jornadas = new Button("Jornadas", e -> abrirJornadas(edicion));
        Button cerrar = new Button("Cerrar edición", e -> confirmarCierre(edicion));
        cerrar.addThemeVariants(ButtonVariant.ERROR);
        cerrar.setEnabled(!edicion.cerrada());
        return new HorizontalLayout(jornadas, cerrar);
    }

    private void convocar() {
        EdicionForm form = new EdicionForm();
        try {
            binder.writeBean(form);
            service.convocar(form);
            Avisos.exito("Edición " + form.getAnio() + " convocada");
            binder.readBean(new EdicionForm());
            refrescar();
        } catch (ValidationException e) {
            Avisos.error("Revisa los campos marcados");
        } catch (BusinessException e) {
            Avisos.error(e.getMessage());
        }
    }

    private void confirmarCierre(EdicionResumen edicion) {
        ConfirmDialog dialogo = new ConfirmDialog();
        dialogo.setHeader("Cerrar la edición " + edicion.anio());
        dialogo.setText("Una edición cerrada se conserva íntegra y ya no puede modificarse: asigna antes los premios. ¿Continuar?");
        dialogo.setCancelable(true);
        dialogo.setConfirmText("Cerrar");
        dialogo.addConfirmListener(e -> {
            try {
                service.cerrar(edicion.id());
                Avisos.exito("Edición cerrada");
                refrescar();
            } catch (BusinessException ex) {
                Avisos.error(ex.getMessage());
            }
        });
        dialogo.open();
    }

    private void abrirJornadas(EdicionResumen edicion) {
        Dialog dialogo = new Dialog();
        dialogo.setHeaderTitle("Jornadas de la edición " + edicion.anio());

        Grid<JornadaResumen> jornadas = new Grid<>();
        jornadas.addColumn(j -> Etiquetas.fecha(j.fecha())).setHeader("Fecha");
        jornadas.addColumn(j -> Etiquetas.fase(j.fase())).setHeader("Fase");
        jornadas.setItems(service.jornadasDe(edicion.id()));

        DatePicker fecha = new DatePicker("Fecha");
        Select<Fase> fase = new Select<>();
        fase.setLabel("Fase");
        fase.setItems(Arrays.asList(Fase.values()));
        fase.setItemLabelGenerator(Etiquetas::fase);
        Button anadir = new Button("Añadir jornada", e -> {
            if (fecha.getValue() == null || fase.getValue() == null) {
                Avisos.error("Indica la fecha y la fase");
                return;
            }
            try {
                service.crearJornada(edicion.id(), fecha.getValue(), fase.getValue());
                jornadas.setItems(service.jornadasDe(edicion.id()));
            } catch (BusinessException ex) {
                Avisos.error(ex.getMessage());
            }
        });
        anadir.setEnabled(!edicion.cerrada());

        dialogo.add(new VerticalLayout(jornadas, new HorizontalLayout(fecha, fase, anadir)));
        dialogo.getFooter().add(new Button("Cerrar", e -> dialogo.close()));
        dialogo.open();
    }

    private void refrescar() {
        grid.setItems(service.listar());
    }
}
