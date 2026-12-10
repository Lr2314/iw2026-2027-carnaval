package com.iwcarnaval.portal;

import com.iwcarnaval.archivo.ArchivoService;
import com.iwcarnaval.archivo.Premiados;
import com.iwcarnaval.views.Etiquetas;
import com.iwcarnaval.views.Iconos;
import com.vaadin.flow.component.html.Div;
import com.vaadin.flow.component.html.H2;
import com.vaadin.flow.component.html.Span;
import com.vaadin.flow.router.PageTitle;
import com.vaadin.flow.router.Route;
import com.vaadin.flow.router.RouterLink;
import com.vaadin.flow.server.auth.AnonymousAllowed;

/** Premiados: agrupaciones y piezas con premio, con el año y el detalle de cada reconocimiento. */
@Route("premiados")
@PageTitle("Premiados | Carnaval de Cádiz")
@AnonymousAllowed
public class PremiadosPortalView extends Div {

    public PremiadosPortalView(ArchivoService archivo) {
        add(Tarjetas.titulo("Premiados", "Los reconocimientos del concurso, de la edición más reciente a la más antigua."));
        Premiados premiados = archivo.premiados();

        Div agrupaciones = new Div(new H2("Agrupaciones"));
        agrupaciones.addClassName("seccion");
        if (premiados.agrupaciones().isEmpty()) {
            agrupaciones.add(Tarjetas.vacio("Todavía no hay agrupaciones premiadas."));
        }
        for (Premiados.PremioAgrupacion p : premiados.agrupaciones()) {
            RouterLink link = new RouterLink();
            link.setRoute(AgrupacionPortalView.class, p.agrupacionId().toString());
            link.addClassNames("fila-lista", "modalidad-" + Etiquetas.slug(p.modalidad()));
            Span nombre = new Span(p.nombre());
            nombre.getStyle().set("font-weight", "800");
            Span sub = new Span(Etiquetas.modalidad(p.modalidad()) + ". Edición " + p.anio());
            sub.getStyle().set("display", "block").set("color", "var(--c-suave)");
            Div datos = new Div(nombre, sub);
            datos.addClassName("grande");
            link.add(Iconos.de(Iconos.de(p.modalidad())), datos, Tarjetas.insigniaPremio(p.detalle()));
            agrupaciones.add(link);
        }
        add(agrupaciones);

        Div piezas = new Div(new H2("Piezas"));
        piezas.addClassName("seccion");
        if (premiados.piezas().isEmpty()) {
            piezas.add(Tarjetas.vacio("Todavía no hay piezas premiadas."));
        }
        premiados.piezas().forEach(p -> {
            Span titulo = new Span(p.titulo());
            titulo.getStyle().set("font-weight", "800");
            Span sub = new Span(Etiquetas.tipoPieza(p.tipo()) + (p.autor() == null ? "" : ". Letra de " + p.autor()));
            sub.getStyle().set("display", "block").set("color", "var(--c-suave)");
            Div datos = new Div(titulo, sub);
            datos.addClassName("grande");
            Div fila = new Div(Iconos.de("music-2"), datos, Tarjetas.insigniaPremio(p.detallePremio()));
            fila.addClassName("fila-lista");
            piezas.add(fila);
        });
        add(piezas);
    }
}
