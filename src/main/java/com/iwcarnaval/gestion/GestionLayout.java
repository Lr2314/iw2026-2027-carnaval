package com.iwcarnaval.gestion;

import com.iwcarnaval.actuacion.PiezasView;
import com.iwcarnaval.actuacion.PuntuarView;
import com.iwcarnaval.actuacion.SorteoView;
import com.iwcarnaval.agrupacion.AgrupacionesView;
import com.iwcarnaval.agrupacion.InscripcionesView;
import com.iwcarnaval.edicion.EdicionesView;
import com.iwcarnaval.jurado.JuradoView;
import com.iwcarnaval.usuario.UsuariosView;
import com.iwcarnaval.views.Iconos;
import com.vaadin.flow.component.Component;
import com.vaadin.flow.component.applayout.AppLayout;
import com.vaadin.flow.component.applayout.DrawerToggle;
import com.vaadin.flow.component.button.Button;
import com.vaadin.flow.component.button.ButtonVariant;
import com.vaadin.flow.component.html.Anchor;
import com.vaadin.flow.component.html.Div;
import com.vaadin.flow.component.html.Span;
import com.vaadin.flow.component.sidenav.SideNav;
import com.vaadin.flow.component.sidenav.SideNavItem;
import com.vaadin.flow.router.Layout;
import com.vaadin.flow.spring.security.AuthenticationContext;
import jakarta.annotation.security.PermitAll;

/**
 * Marco del back-office: barra superior con el botón «Ver web pública» y menú lateral según el rol.
 * Solo accede quien ha iniciado sesión; cada vista añade su propia restricción de rol.
 */
@Layout("/gestion")
@PermitAll
public class GestionLayout extends AppLayout {

    public GestionLayout(AuthenticationContext authentication) {
        Span marca = new Span(Iconos.de("drama"), new Span("Gestión del concurso"));
        marca.addClassName("gestion-marca");

        Anchor web = new Anchor("/", "");
        web.add(Iconos.de("globe"), new Span("Ver web pública"));
        web.addClassName("boton-web");

        Span usuario = new Span(Iconos.de("user-round"), new Span(authentication.getPrincipalName().orElse("")));
        usuario.addClassName("usuario");
        Button salir = new Button("Salir", Iconos.de("log-out"), e -> authentication.logout());
        salir.addThemeVariants(ButtonVariant.TERTIARY);

        Div separador = new Div();
        separador.addClassName("separador");
        Div barra = new Div(new DrawerToggle(), marca, separador, web, usuario, salir);
        barra.addClassName("gestion-barra");
        addToNavbar(barra);
        addToDrawer(menu(authentication));
    }

    private SideNav menu(AuthenticationContext authentication) {
        SideNav menu = new SideNav();
        if (authentication.hasRole("MUNICIPAL")) {
            menu.addItem(item("Panel", "layout-dashboard", PanelView.class),
                    item("Ediciones", "calendar-days", EdicionesView.class),
                    item("Agrupaciones", "users", AgrupacionesView.class),
                    item("Inscripciones", "clipboard-list", InscripcionesView.class),
                    item("Sorteo y programación", "list-checks", SorteoView.class),
                    item("Repertorio", "music-2", PiezasView.class),
                    item("Jurado", "shield-check", JuradoView.class),
                    item("Usuarios", "user-cog", UsuariosView.class));
        } else {
            if (authentication.hasRole("AGRUPACION")) {
                menu.addItem(item("Mi inscripción", "clipboard-list", InscripcionesView.class));
            }
            if (authentication.hasRole("JURADO")) {
                menu.addItem(item("Puntuar", "star", PuntuarView.class));
            }
        }
        return menu;
    }

    private static SideNavItem item(String texto, String icono, Class<? extends Component> destino) {
        SideNavItem item = new SideNavItem(texto, destino);
        item.setPrefixComponent(Iconos.de(icono));
        return item;
    }
}
