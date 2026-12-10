package com.iwcarnaval.portal;

import com.iwcarnaval.agrupacion.Modalidad;
import com.iwcarnaval.gestion.PanelView;
import com.iwcarnaval.views.Etiquetas;
import com.iwcarnaval.views.Iconos;
import com.iwcarnaval.views.LoginView;
import com.vaadin.flow.component.Component;
import com.vaadin.flow.component.HasElement;
import com.vaadin.flow.component.button.Button;
import com.vaadin.flow.component.html.Anchor;
import com.vaadin.flow.component.html.Div;
import com.vaadin.flow.component.html.Footer;
import com.vaadin.flow.component.html.Header;
import com.vaadin.flow.component.html.Main;
import com.vaadin.flow.component.html.Nav;
import com.vaadin.flow.component.html.Span;
import com.vaadin.flow.router.Layout;
import com.vaadin.flow.router.RouterLayout;
import com.vaadin.flow.router.RouterLink;
import com.vaadin.flow.server.auth.AnonymousAllowed;
import com.vaadin.flow.spring.security.AuthenticationContext;

import java.time.Year;

/**
 * Marco del portal público: cabecera fija con el menú, contenido y pie. Es la cara de la web para
 * aficionados e investigadores; no necesita sesión.
 *
 * <p>La navegación principal incluye un menú desplegable de modalidades con los cuatro bloques de color.
 * El acceso al back-office es un enlace discreto al final de la cabecera.</p>
 */
@Layout
@AnonymousAllowed
public class PortalLayout extends Div implements RouterLayout {

    private final Div contenido = new Div();

    public PortalLayout(AuthenticationContext authentication) {
        addClassName("portal");

        Anchor saltar = new Anchor("#contenido", "Saltar al contenido");
        saltar.addClassName("saltar");

        Main principal = new Main(contenido);
        principal.setId("contenido");
        principal.addClassName("portal-principal");
        contenido.addClassName("portal-contenedor");

        add(saltar, cabecera(authentication), principal, pie(authentication));
    }

    private Header cabecera(AuthenticationContext authentication) {
        Nav nav = new Nav();
        nav.addClassName("portal-nav");
        nav.getElement().setAttribute("aria-label", "Navegación principal");

        Button alternar = new Button(Iconos.de("menu"));
        alternar.addClassName("portal-menu-toggle");
        alternar.getElement().setAttribute("aria-label", "Abrir o cerrar el menú");
        alternar.addClickListener(e -> nav.setClassName("abierto", !nav.hasClassName("abierto")));

        nav.add(enlace("Agrupaciones", "users", AgrupacionesPortalView.class),
                modalidades(),
                enlace("Repertorio", "music-2", RepertorioPortalView.class),
                enlace("Autores", "feather", AutoresPortalView.class),
                enlace("Premiados", "award", PremiadosPortalView.class),
                enlace("Orden de actuación", "calendar-days", OrdenActuacionPortalView.class),
                enlace("Archivo", "archive", ArchivoPortalView.class),
                acceso(authentication));

        RouterLink marca = new RouterLink();
        marca.setRoute(InicioPortalView.class);
        marca.addClassName("portal-marca");
        Div texto = new Div();
        Span nombre = new Span("Carnaval de Cádiz");
        nombre.getElement().getStyle().set("display", "block").set("font-weight", "800").set("font-size", "1.15rem");
        Span lema = new Span("Concurso y archivo");
        lema.addClassName("lema");
        lema.getElement().getStyle().set("display", "block").set("font-size", ".72rem")
                .set("letter-spacing", ".12em").set("text-transform", "uppercase").set("color", "#aebde0");
        texto.add(nombre, lema);
        marca.add(Iconos.de("drama"), texto);

        Div barra = new Div(marca, alternar, nav);
        barra.addClassNames("portal-contenedor", "portal-barra");
        Header cabecera = new Header(barra);
        cabecera.addClassName("portal-cabecera");
        return cabecera;
    }

    private Component modalidades() {
        Button disparador = new Button();
        disparador.addClassName("enlace");
        for (Component c : new Component[]{Iconos.de("music"), new Span("Modalidades"), Iconos.de("chevron-down")}) {
            disparador.getElement().appendChild(c.getElement());
        }
        disparador.getElement().setAttribute("aria-haspopup", "true");

        Div panel = new Div();
        panel.addClassName("desplegable-panel");
        for (Modalidad m : Modalidad.values()) {
            RouterLink bloque = new RouterLink();
            bloque.setRoute(ModalidadPortalView.class, Etiquetas.slug(m));
            bloque.addClassNames("bloque-modalidad", "modalidad-" + Etiquetas.slug(m));
            Span titulo = new Span(Etiquetas.modalidadPlural(m));
            titulo.getElement().getStyle().set("font-weight", "800").set("font-size", "1.15rem");
            Span sub = new Span("Ver fichas");
            sub.addClassName("sub");
            bloque.add(Iconos.de(Iconos.de(m)), titulo, sub);
            panel.add(bloque);
        }
        Div desplegable = new Div(disparador, panel);
        desplegable.addClassName("desplegable");
        disparador.addClickListener(e -> desplegable.setClassName("abierto", !desplegable.hasClassName("abierto")));
        return desplegable;
    }

    private static RouterLink enlace(String texto, String icono, Class<? extends Component> destino) {
        RouterLink link = new RouterLink();
        link.setRoute(destino);
        link.add(Iconos.de(icono), new Span(texto));
        return link;
    }

    /** Acceso discreto: «Acceso» sin sesión; «Gestión» si el usuario ya ha iniciado sesión. */
    private static RouterLink acceso(AuthenticationContext authentication) {
        RouterLink link = new RouterLink();
        link.addClassName("acceso");
        if (authentication.isAuthenticated()) {
            link.setRoute(PanelView.class);
            link.add(Iconos.de("layout-dashboard"), new Span("Gestión"));
        } else {
            link.setRoute(LoginView.class);
            link.add(Iconos.de("log-in"), new Span("Acceso"));
        }
        return link;
    }

    private Footer pie(AuthenticationContext authentication) {
        Div izquierda = new Div(new Span("Carnaval de Cádiz. Concurso oficial y memoria histórica de agrupaciones, "
                + "repertorio y autores. " + Year.now().getValue()));
        Div derecha = new Div(acceso(authentication));
        Div interior = new Div(izquierda, derecha);
        interior.addClassName("portal-contenedor");
        Footer pie = new Footer(interior);
        pie.addClassName("portal-pie");
        return pie;
    }

    @Override
    public void showRouterLayoutContent(HasElement contenidoNuevo) {
        contenido.getElement().removeAllChildren();
        if (contenidoNuevo != null) {
            contenido.getElement().appendChild(contenidoNuevo.getElement());
        }
    }
}
