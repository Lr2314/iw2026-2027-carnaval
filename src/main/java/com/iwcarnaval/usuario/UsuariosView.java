package com.iwcarnaval.usuario;

import com.iwcarnaval.common.BusinessException;
import com.iwcarnaval.gestion.PaginaGestion;
import com.iwcarnaval.views.Avisos;
import com.iwcarnaval.views.Etiquetas;
import com.vaadin.flow.component.Component;
import com.vaadin.flow.component.button.Button;
import com.vaadin.flow.component.button.ButtonVariant;
import com.vaadin.flow.component.formlayout.FormLayout;
import com.vaadin.flow.component.grid.Grid;
import com.vaadin.flow.component.html.Div;
import com.vaadin.flow.component.select.Select;
import com.vaadin.flow.component.textfield.PasswordField;
import com.vaadin.flow.component.textfield.TextField;
import com.vaadin.flow.component.shared.Tooltip;
import com.vaadin.flow.router.PageTitle;
import com.vaadin.flow.router.Route;
import com.vaadin.flow.spring.security.AuthenticationContext;
import jakarta.annotation.security.RolesAllowed;

import java.util.Arrays;

/**
 * Usuarios y permisos. Un administrador no puede desactivarse a sí mismo ni desactivar a otros administradores:
 * el botón aparece deshabilitado con una explicación y, además, el servicio lo rechaza.
 */
@Route("gestion/usuarios")
@PageTitle("Usuarios | Gestión del concurso")
@RolesAllowed("MUNICIPAL")
public class UsuariosView extends PaginaGestion {

    private final UsuarioService service;
    private final String solicitante;
    private final Grid<UsuarioResumen> grid = new Grid<>();

    public UsuariosView(UsuarioService service, AuthenticationContext authentication) {
        super("Usuarios", "Cuentas de acceso y roles. Las cuentas de administrador están protegidas frente a la desactivación.");
        this.service = service;
        this.solicitante = authentication.getPrincipalName().orElse("");

        TextField username = new TextField("Usuario");
        PasswordField password = new PasswordField("Contraseña (mínimo 8 caracteres)");
        Select<Rol> rol = new Select<>();
        rol.setLabel("Rol");
        rol.setItems(Arrays.asList(Rol.values()));
        rol.setItemLabelGenerator(Etiquetas::rol);
        TextField email = new TextField("Correo");

        Button crear = new Button("Crear usuario", e -> {
            try {
                if (rol.getValue() == null) {
                    Avisos.error("Elige el rol");
                    return;
                }
                service.crear(username.getValue(), password.getValue(), rol.getValue(), email.getValue());
                Avisos.exito("Usuario creado");
                username.clear();
                password.clear();
                email.clear();
                refrescar();
            } catch (BusinessException | IllegalArgumentException ex) {
                Avisos.error(ex.getMessage());
            }
        });
        crear.addThemeVariants(ButtonVariant.PRIMARY);

        grid.addColumn(UsuarioResumen::username).setHeader("Usuario");
        grid.addColumn(u -> Etiquetas.rol(u.rol())).setHeader("Rol");
        grid.addColumn(UsuarioResumen::email).setHeader("Correo");
        grid.addColumn(u -> Etiquetas.si(u.activo())).setHeader("Activo");
        grid.addComponentColumn(this::interruptor).setHeader("Acción");

        add(tarjeta("Nuevo usuario", new FormLayout(username, password, rol, email), crear), tarjeta("Cuentas", grid));
        refrescar();
    }

    /** Botón de activar o desactivar; deshabilitado (con explicación) para uno mismo y para los administradores. */
    private Component interruptor(UsuarioResumen u) {
        Button boton = new Button(u.activo() ? "Desactivar" : "Activar");
        boolean protegida = u.activo() && (u.username().equals(solicitante) || u.rol() == Rol.MUNICIPAL);
        if (protegida) {
            boton.setEnabled(false);
            String motivo = u.username().equals(solicitante)
                    ? "No puedes desactivar tu propia cuenta"
                    : "Las cuentas de administrador no pueden desactivarse";
            // Un botón deshabilitado no recibe eventos: el aviso va en un contenedor que sí los recibe.
            Div envoltura = new Div(boton);
            Tooltip.forComponent(envoltura).withText(motivo);
            envoltura.getElement().setAttribute("title", motivo);
            return envoltura;
        }
        boton.addClickListener(e -> {
            try {
                if (u.activo()) {
                    service.desactivar(u.id(), solicitante);
                } else {
                    service.activar(u.id());
                }
                refrescar();
            } catch (BusinessException ex) {
                Avisos.error(ex.getMessage());
            }
        });
        return boton;
    }

    private void refrescar() {
        grid.setItems(service.listar());
    }
}
