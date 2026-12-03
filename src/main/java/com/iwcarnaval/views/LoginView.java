package com.iwcarnaval.views;

import com.vaadin.flow.component.html.Anchor;
import com.vaadin.flow.component.html.Div;
import com.vaadin.flow.component.html.H1;
import com.vaadin.flow.component.html.Paragraph;
import com.vaadin.flow.component.login.LoginForm;
import com.vaadin.flow.component.login.LoginI18n;
import com.vaadin.flow.component.orderedlayout.VerticalLayout;
import com.vaadin.flow.router.BeforeEnterEvent;
import com.vaadin.flow.router.BeforeEnterObserver;
import com.vaadin.flow.router.PageTitle;
import com.vaadin.flow.router.Route;
import com.vaadin.flow.server.auth.AnonymousAllowed;

/**
 * Pantalla de inicio de sesión. No usa el marco común ({@code autoLayout = false}).
 */
@Route(value = "acceso", autoLayout = false)
@PageTitle("Iniciar sesión")
@AnonymousAllowed
public class LoginView extends VerticalLayout implements BeforeEnterObserver {

    private final LoginForm login = new LoginForm();

    public LoginView() {
        LoginI18n i18n = LoginI18n.createDefault();
        i18n.getForm().setTitle("Acceso");
        i18n.getForm().setUsername("Usuario");
        i18n.getForm().setPassword("Contraseña");
        i18n.getForm().setSubmit("Entrar");
        i18n.getErrorMessage().setTitle("Usuario o contraseña incorrectos");
        i18n.getErrorMessage().setMessage("Comprueba los datos e inténtalo de nuevo.");
        login.setI18n(i18n);
        login.setAction("acceso");         // Spring Security procesa el POST a /acceso
        login.setForgotPasswordButtonVisible(false);

        setSizeFull();
        setAlignItems(Alignment.CENTER);
        setJustifyContentMode(JustifyContentMode.CENTER);
        Div volver = new Div(new Anchor("/", "Volver a la web pública"));
        add(new H1("Carnaval de Cádiz"), new Paragraph("Acceso para administradores, jurado y agrupaciones"), login, volver);
    }

    /** Si Spring Security redirige con {@code ?error}, se muestra el mensaje de error. */
    @Override
    public void beforeEnter(BeforeEnterEvent event) {
        if (event.getLocation().getQueryParameters().getParameters().containsKey("error")) {
            login.setError(true);
        }
    }
}
