package com.iwcarnaval.portal;

import com.iwcarnaval.archivo.ArchivoService;
import com.iwcarnaval.archivo.AutorFicha;
import com.iwcarnaval.common.BusinessException;
import com.iwcarnaval.views.Avisos;
import com.iwcarnaval.views.Etiquetas;
import com.iwcarnaval.views.Iconos;
import com.vaadin.flow.component.html.Div;
import com.vaadin.flow.component.html.H1;
import com.vaadin.flow.component.html.H2;
import com.vaadin.flow.component.html.Paragraph;
import com.vaadin.flow.component.html.Span;
import com.vaadin.flow.router.BeforeEvent;
import com.vaadin.flow.router.HasUrlParameter;
import com.vaadin.flow.router.PageTitle;
import com.vaadin.flow.router.Route;
import com.vaadin.flow.server.auth.AnonymousAllowed;

import java.util.UUID;

/** Ficha pública de un autor ({@code /autor/<id>}) con su obra catalogada. */
@Route("autor")
@PageTitle("Autor | Carnaval de Cádiz")
@AnonymousAllowed
public class AutorPortalView extends Div implements HasUrlParameter<String> {

    private final ArchivoService archivo;

    public AutorPortalView(ArchivoService archivo) {
        this.archivo = archivo;
    }

    @Override
    public void setParameter(BeforeEvent evento, String parametro) {
        try {
            mostrar(archivo.fichaAutor(UUID.fromString(parametro)));
        } catch (IllegalArgumentException | BusinessException e) {
            Avisos.error("El autor solicitado no existe");
            evento.forwardTo(AutoresPortalView.class);
        }
    }

    private void mostrar(AutorFicha ficha) {
        removeAll();
        Div cabecera = new Div(Iconos.de("feather"),
                new Div(Tarjetas.pildora("Autor", false), new H1(ficha.autor().nombreCompleto()),
                        new Paragraph(ficha.autor().piezas() + " piezas catalogadas")));
        cabecera.addClassName("cabecera-ficha");
        cabecera.getStyle().set("--c-modalidad", "var(--c-marino)");
        add(cabecera);
        Div seccion = new Div(new H2("Obra catalogada"));
        seccion.addClassName("seccion");
        ficha.piezas().forEach(p -> {
            Div datos = new Div(new Span(p.titulo()));
            datos.addClassName("grande");
            datos.getStyle().set("font-weight", "800");
            if (!p.interpretaciones().isEmpty()) {
                Span small = new Span("Interpretada por " + String.join(", ", p.interpretaciones()));
                small.getStyle().set("display", "block").set("font-weight", "400").set("color", "var(--c-suave)");
                datos.add(small);
            }
            Div fila = new Div(Tarjetas.pildora(Etiquetas.tipoPieza(p.tipo()), true), datos);
            fila.addClassName("fila-lista");
            if (p.tienePremio()) {
                fila.add(Tarjetas.insigniaPremio(p.detallePremio()));
            }
            seccion.add(fila);
        });
        add(seccion);
    }
}
