package com.iwcarnaval.gestion;

import com.iwcarnaval.agrupacion.EstadoInscripcion;
import com.iwcarnaval.views.Etiquetas;
import com.vaadin.flow.component.Component;
import com.vaadin.flow.component.html.Div;
import com.vaadin.flow.component.html.H1;
import com.vaadin.flow.component.html.H2;
import com.vaadin.flow.component.html.Paragraph;
import com.vaadin.flow.component.html.Span;

/** Base de las pantallas del back-office: título, subtítulo y tarjetas con el mismo aspecto. */
public abstract class PaginaGestion extends Div {

    protected PaginaGestion(String titulo, String subtitulo) {
        addClassName("gestion-pagina");
        H1 h1 = new H1(titulo);
        h1.addClassName("gestion-titulo");
        add(h1);
        if (subtitulo != null) {
            Paragraph p = new Paragraph(subtitulo);
            p.addClassName("gestion-sub");
            add(p);
        }
    }

    /** Tarjeta blanca con título y contenido. */
    protected static Div tarjeta(String titulo, Component... contenido) {
        Div tarjeta = new Div();
        tarjeta.addClassName("tarjeta");
        if (titulo != null) {
            tarjeta.add(new H2(titulo));
        }
        tarjeta.add(contenido);
        return tarjeta;
    }

    /** Etiqueta de color con el estado de una inscripción. */
    public static Span estado(EstadoInscripcion estado) {
        Span span = new Span(Etiquetas.estado(estado));
        span.addClassNames("estado", "estado-" + estado.name().toLowerCase());
        return span;
    }
}
