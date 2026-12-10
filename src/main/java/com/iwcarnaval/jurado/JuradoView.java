package com.iwcarnaval.jurado;

import com.iwcarnaval.common.BusinessException;
import com.iwcarnaval.gestion.PaginaGestion;
import com.iwcarnaval.views.Avisos;
import com.vaadin.flow.component.button.Button;
import com.vaadin.flow.component.button.ButtonVariant;
import com.vaadin.flow.component.formlayout.FormLayout;
import com.vaadin.flow.component.grid.Grid;
import com.vaadin.flow.component.textfield.PasswordField;
import com.vaadin.flow.component.textfield.TextField;
import com.vaadin.flow.data.binder.BeanValidationBinder;
import com.vaadin.flow.data.binder.ValidationException;
import com.vaadin.flow.router.PageTitle;
import com.vaadin.flow.router.Route;
import jakarta.annotation.security.RolesAllowed;

/** Gestión del jurado: alta de miembros con su cuenta de acceso. Solo administradores. */
@Route("gestion/jurado")
@PageTitle("Jurado | Gestión del concurso")
@RolesAllowed("MUNICIPAL")
public class JuradoView extends PaginaGestion {

    private final JuradoService service;
    private final Grid<JuradoResumen> grid = new Grid<>();
    private final BeanValidationBinder<JuradoForm> binder = new BeanValidationBinder<>(JuradoForm.class);

    public JuradoView(JuradoService service) {
        super("Jurado", "Alta de los miembros del jurado y de su cuenta para registrar puntuaciones.");
        this.service = service;

        TextField nombre = new TextField("Nombre");
        TextField apellidos = new TextField("Apellidos");
        TextField especialidad = new TextField("Especialidad");
        TextField username = new TextField("Usuario");
        PasswordField password = new PasswordField("Contraseña (mínimo 8 caracteres)");
        TextField email = new TextField("Correo");
        binder.forField(nombre).bind("nombre");
        binder.forField(apellidos).bind("apellidos");
        binder.forField(especialidad).bind("especialidad");
        binder.forField(username).bind("username");
        binder.forField(password).bind("password");
        binder.forField(email).bind("email");

        Button alta = new Button("Dar de alta", e -> alta());
        alta.addThemeVariants(ButtonVariant.PRIMARY);

        grid.addColumn(JuradoResumen::nombreCompleto).setHeader("Nombre");
        grid.addColumn(JuradoResumen::especialidad).setHeader("Especialidad");
        grid.addColumn(JuradoResumen::username).setHeader("Usuario");

        add(tarjeta("Nuevo miembro", new FormLayout(nombre, apellidos, especialidad, username, password, email), alta),
                tarjeta("Miembros del jurado", grid));
        refrescar();
    }

    private void alta() {
        JuradoForm form = new JuradoForm();
        try {
            binder.writeBean(form);
            service.alta(form);
            Avisos.exito("Miembro del jurado dado de alta");
            binder.readBean(new JuradoForm());
            refrescar();
        } catch (ValidationException e) {
            Avisos.error("Revisa los campos marcados");
        } catch (BusinessException e) {
            Avisos.error(e.getMessage());
        }
    }

    private void refrescar() {
        grid.setItems(service.listar());
    }
}
