package com.iwcarnaval.agrupacion;

import com.iwcarnaval.common.BusinessException;
import com.iwcarnaval.gestion.PaginaGestion;
import com.iwcarnaval.views.Avisos;
import com.iwcarnaval.views.Etiquetas;
import com.vaadin.flow.component.button.Button;
import com.vaadin.flow.component.button.ButtonVariant;
import com.vaadin.flow.component.formlayout.FormLayout;
import com.vaadin.flow.component.grid.Grid;
import com.vaadin.flow.component.orderedlayout.HorizontalLayout;
import com.vaadin.flow.component.select.Select;
import com.vaadin.flow.component.textfield.TextField;
import com.vaadin.flow.data.binder.BeanValidationBinder;
import com.vaadin.flow.data.binder.ValidationException;
import com.vaadin.flow.router.PageTitle;
import com.vaadin.flow.router.Route;
import jakarta.annotation.security.RolesAllowed;

import java.util.Arrays;

/** Gestión de agrupaciones: alta y modificación de la ficha permanente. Solo administradores. */
@Route("gestion/agrupaciones")
@PageTitle("Agrupaciones | Gestión del concurso")
@RolesAllowed("MUNICIPAL")
public class AgrupacionesView extends PaginaGestion {

    private final AgrupacionService service;
    private final Grid<AgrupacionResumen> grid = new Grid<>();
    private final BeanValidationBinder<AgrupacionForm> binder = new BeanValidationBinder<>(AgrupacionForm.class);
    private AgrupacionResumen seleccionada;   // null = se está creando una nueva

    public AgrupacionesView(AgrupacionService service) {
        super("Agrupaciones", "Ficha permanente de cada agrupación. Los datos de cada año se gestionan en su inscripción.");
        this.service = service;

        TextField nombre = new TextField("Nombre");
        Select<Modalidad> modalidad = new Select<>();
        modalidad.setLabel("Modalidad");
        modalidad.setItems(Arrays.asList(Modalidad.values()));
        modalidad.setItemLabelGenerator(Etiquetas::modalidad);
        TextField localidad = new TextField("Localidad");
        TextField imagen = new TextField("Dirección de la imagen (opcional)");
        imagen.setHelperText("Debe empezar por http:// o https://");

        binder.forField(nombre).bind("nombre");
        binder.forField(modalidad).bind("modalidad");
        binder.forField(localidad).bind("localidad");
        binder.forField(imagen).bind("imagenUrl");
        binder.readBean(new AgrupacionForm());

        Button guardar = new Button("Guardar", e -> guardar());
        guardar.addThemeVariants(ButtonVariant.PRIMARY);
        Button nueva = new Button("Nueva", e -> editar(null));

        grid.addColumn(AgrupacionResumen::nombre).setHeader("Nombre").setSortable(true);
        grid.addColumn(a -> Etiquetas.modalidad(a.modalidad())).setHeader("Modalidad");
        grid.addColumn(AgrupacionResumen::localidad).setHeader("Localidad");
        grid.addSelectionListener(e -> editar(e.getFirstSelectedItem().orElse(null)));

        FormLayout formulario = new FormLayout(nombre, modalidad, localidad, imagen);
        add(tarjeta("Datos de la agrupación", formulario, new HorizontalLayout(guardar, nueva)),
                tarjeta("Agrupaciones", grid));
        refrescar();
    }

    private void editar(AgrupacionResumen agrupacion) {
        seleccionada = agrupacion;
        binder.readBean(agrupacion == null ? new AgrupacionForm() : service.formulario(agrupacion.id()));
        if (agrupacion == null) {
            grid.deselectAll();
        }
    }

    private void guardar() {
        AgrupacionForm form = new AgrupacionForm();
        try {
            binder.writeBean(form);
            if (seleccionada == null) {
                service.crear(form);
            } else {
                service.actualizar(seleccionada.id(), form);
            }
            Avisos.exito("Agrupación guardada");
            editar(null);
            refrescar();
        } catch (ValidationException e) {
            Avisos.error("Revisa los campos marcados");
        } catch (BusinessException | IllegalArgumentException e) {
            Avisos.error(e.getMessage());
        }
    }

    private void refrescar() {
        grid.setItems(service.listar());
    }
}
