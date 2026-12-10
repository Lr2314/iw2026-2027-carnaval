package com.iwcarnaval.portal;

import com.iwcarnaval.agrupacion.Modalidad;
import com.iwcarnaval.archivo.TarjetaAgrupacion;
import com.iwcarnaval.views.Etiquetas;
import com.iwcarnaval.views.Iconos;
import com.vaadin.flow.component.Component;
import com.vaadin.flow.component.button.Button;
import com.vaadin.flow.component.html.Div;
import com.vaadin.flow.component.html.H1;
import com.vaadin.flow.component.html.H3;
import com.vaadin.flow.component.html.Image;
import com.vaadin.flow.component.html.Paragraph;
import com.vaadin.flow.component.html.Span;
import com.vaadin.flow.router.RouterLink;

/** Componentes visuales reutilizables del portal: tarjetas, insignias, bloques de modalidad y títulos. */
final class Tarjetas {

    private Tarjetas() {
    }

    /** Título de sección con subtítulo opcional. */
    static Div titulo(String titulo, String subtitulo) {
        H1 h1 = new H1(titulo);
        h1.addClassName("seccion-titulo");
        Div bloque = new Div(h1);
        if (subtitulo != null) {
            Paragraph p = new Paragraph(subtitulo);
            p.addClassName("seccion-sub");
            bloque.add(p);
        }
        return bloque;
    }

    /** Etiqueta en mayúsculas pequeñas. */
    static Span pildora(String texto, boolean suave) {
        Span span = new Span(texto);
        span.addClassName("pildora");
        if (suave) {
            span.addClassName("suave");
        }
        return span;
    }

    /** Insignia dorada de premio, con icono vectorial. */
    static Span insigniaPremio(String detalle) {
        Span insignia = new Span(Iconos.de("award"), new Span(detalle == null || detalle.isBlank() ? "Premiada" : detalle));
        insignia.addClassName("insignia-premio");
        return insignia;
    }

    /** Aviso de que no hay resultados. */
    static Div vacio(String texto) {
        Div div = new Div(new Span(texto));
        div.addClassName("vacio");
        return div;
    }

    /** Bloque de color de una modalidad que enlaza a su página. */
    static RouterLink bloqueModalidad(Modalidad modalidad, String subtitulo) {
        RouterLink bloque = new RouterLink();
        bloque.setRoute(ModalidadPortalView.class, Etiquetas.slug(modalidad));
        bloque.addClassNames("bloque-modalidad", "modalidad-" + Etiquetas.slug(modalidad));
        Span titulo = new Span(Etiquetas.modalidadPlural(modalidad));
        titulo.getElement().getStyle().set("font-weight", "800").set("font-size", "1.3rem");
        Span sub = new Span(subtitulo);
        sub.addClassName("sub");
        bloque.add(Iconos.de(Iconos.de(modalidad)), titulo, sub);
        return bloque;
    }

    /** Tarjeta de agrupación: imagen (o fondo de color con icono), modalidad, premio y datos. */
    static RouterLink tarjetaAgrupacion(TarjetaAgrupacion t) {
        RouterLink tarjeta = new RouterLink();
        tarjeta.setRoute(AgrupacionPortalView.class, t.id().toString());
        tarjeta.addClassNames("tarjeta-agrupacion", "modalidad-" + Etiquetas.slug(t.modalidad()));

        Div medio = new Div();
        medio.addClassName("tarjeta-medio");
        if (t.imagenUrl() != null) {
            Image imagen = new Image(t.imagenUrl(), "Imagen de " + t.nombre());
            imagen.getElement().setAttribute("loading", "lazy");
            medio.add(imagen);
        } else {
            medio.add(Iconos.de(Iconos.de(t.modalidad())));
        }
        medio.add(pildora(Etiquetas.modalidad(t.modalidad()), false));
        if (t.premiada()) {
            medio.add(insigniaPremio(t.detallePremio()));
        }

        H3 nombre = new H3(t.nombre());
        Div meta = new Div();
        meta.addClassName("meta");
        if (t.localidad() != null) {
            meta.add(new Span(Iconos.de("map-pin"), new Span(t.localidad())));
        }
        meta.add(new Span(Iconos.de("calendar-days"),
                new Span(t.participaciones() + (t.participaciones() == 1 ? " edición" : " ediciones"))));
        Div cuerpo = new Div(nombre, meta);
        cuerpo.addClassName("tarjeta-cuerpo");
        tarjeta.add(medio, cuerpo);
        return tarjeta;
    }

    /** Número de orden de actuación en un círculo. */
    static Component orden(Integer orden) {
        Span span = new Span(orden == null ? "-" : String.valueOf(orden));
        span.addClassName("orden");
        return span;
    }

    /**
     * Botón de filtro con forma de chip. El estado activo se marca con la clase {@code activo} y con
     * {@code aria-pressed}, para que lo anuncien los lectores de pantalla.
     *
     * @param texto  texto del chip
     * @param icono  nombre del icono o {@code null}
     * @param clase  clase adicional (p. ej. {@code modalidad-coro} o {@code premio}) o {@code null}
     */
    static Button chip(String texto, String icono, String clase) {
        Button chip = new Button();
        chip.addClassName("chip");
        if (clase != null) {
            chip.addClassName(clase);
        }
        if (icono != null) {
            chip.getElement().appendChild(Iconos.de(icono).getElement());
        }
        chip.getElement().appendChild(new Span(texto).getElement());
        chip.getElement().setAttribute("aria-pressed", "false");
        return chip;
    }

    /** Marca o desmarca un chip. */
    static void activar(Button chip, boolean activo) {
        chip.setClassName("activo", activo);
        chip.getElement().setAttribute("aria-pressed", String.valueOf(activo));
    }
}
