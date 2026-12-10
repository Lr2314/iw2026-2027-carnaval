package com.iwcarnaval.portal;

import com.iwcarnaval.archivo.ArchivoService;
import com.iwcarnaval.archivo.AutorResumen;
import com.iwcarnaval.views.Iconos;
import com.vaadin.flow.component.html.Div;
import com.vaadin.flow.component.html.H3;
import com.vaadin.flow.component.html.Paragraph;
import com.vaadin.flow.component.html.Span;
import com.vaadin.flow.router.PageTitle;
import com.vaadin.flow.router.Route;
import com.vaadin.flow.router.RouterLink;
import com.vaadin.flow.server.auth.AnonymousAllowed;

/** Autores de letras con el número de piezas catalogadas y las premiadas. */
@Route("autores")
@PageTitle("Autores | Carnaval de Cádiz")
@AnonymousAllowed
public class AutoresPortalView extends Div {

    public AutoresPortalView(ArchivoService archivo) {
        add(Tarjetas.titulo("Autores", "Quién escribe el Carnaval y qué ha escrito."));
        var autores = archivo.autores();
        if (autores.isEmpty()) {
            add(Tarjetas.vacio("Todavía no hay autores catalogados."));
            return;
        }
        Div rejilla = new Div();
        rejilla.addClassNames("rejilla", "col-3");
        for (AutorResumen a : autores) {
            RouterLink tarjeta = new RouterLink();
            tarjeta.setRoute(AutorPortalView.class, a.id().toString());
            tarjeta.addClassName("tarjeta-acceso");
            Paragraph datos = new Paragraph(a.piezas() + (a.piezas() == 1 ? " pieza catalogada" : " piezas catalogadas"));
            tarjeta.add(Iconos.de("feather"), new H3(a.nombreCompleto()), datos);
            if (a.piezasPremiadas() > 0) {
                tarjeta.add(Tarjetas.insigniaPremio(a.piezasPremiadas() + (a.piezasPremiadas() == 1 ? " pieza premiada" : " piezas premiadas")));
            } else {
                tarjeta.add(new Span());
            }
            rejilla.add(tarjeta);
        }
        add(rejilla);
    }
}
