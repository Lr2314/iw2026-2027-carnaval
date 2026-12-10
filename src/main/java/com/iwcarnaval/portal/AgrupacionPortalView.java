package com.iwcarnaval.portal;

import com.iwcarnaval.agrupacion.ComponenteResumen;
import com.iwcarnaval.agrupacion.RolComponente;
import com.iwcarnaval.archivo.ArchivoService;
import com.iwcarnaval.archivo.FichaAgrupacion;
import com.iwcarnaval.common.BusinessException;
import com.iwcarnaval.views.Avisos;
import com.iwcarnaval.views.Etiquetas;
import com.iwcarnaval.views.Iconos;
import com.vaadin.flow.component.html.Div;
import com.vaadin.flow.component.html.H1;
import com.vaadin.flow.component.html.H2;
import com.vaadin.flow.component.html.H3;
import com.vaadin.flow.component.html.Paragraph;
import com.vaadin.flow.component.html.Span;
import com.vaadin.flow.router.BeforeEvent;
import com.vaadin.flow.router.HasUrlParameter;
import com.vaadin.flow.router.PageTitle;
import com.vaadin.flow.router.Route;
import com.vaadin.flow.server.auth.AnonymousAllowed;

import java.util.UUID;
import java.util.stream.Collectors;

/**
 * Ficha pública de una agrupación ({@code /agrupacion/<id>}): modalidad, trayectoria año a año,
 * componentes, resultados y premios. La dirección identifica la agrupación, así que se puede compartir.
 */
@Route("agrupacion")
@PageTitle("Ficha de agrupación | Carnaval de Cádiz")
@AnonymousAllowed
public class AgrupacionPortalView extends Div implements HasUrlParameter<String> {

    private final ArchivoService archivo;

    public AgrupacionPortalView(ArchivoService archivo) {
        this.archivo = archivo;
    }

    @Override
    public void setParameter(BeforeEvent evento, String parametro) {
        try {
            mostrar(archivo.ficha(UUID.fromString(parametro)));
        } catch (IllegalArgumentException | BusinessException e) {
            Avisos.error("La agrupación solicitada no existe");
            evento.forwardTo(AgrupacionesPortalView.class);
        }
    }

    private void mostrar(FichaAgrupacion ficha) {
        removeAll();
        var a = ficha.agrupacion();
        Div cabecera = new Div();
        cabecera.addClassNames("cabecera-ficha", "modalidad-" + Etiquetas.slug(a.modalidad()));
        Div texto = new Div(Tarjetas.pildora(Etiquetas.modalidad(a.modalidad()), false), new H1(a.nombre()));
        if (a.localidad() != null) {
            Paragraph localidad = new Paragraph(a.localidad());
            localidad.getStyle().set("margin", "0");
            texto.add(localidad);
        }
        ficha.participaciones().stream().filter(p -> p.detallePremio() != null).findFirst().ifPresent(p -> {
            Div premio = new Div(Tarjetas.insigniaPremio(p.detallePremio() + " " + p.anio()));
            premio.getStyle().set("margin-top", "10px");
            texto.add(premio);
        });
        cabecera.add(Iconos.de(Iconos.de(a.modalidad())), texto);
        add(cabecera);

        Div seccion = new Div(new H2("Trayectoria"));
        seccion.addClassName("seccion");
        if (ficha.participaciones().isEmpty()) {
            seccion.add(Tarjetas.vacio("Todavía no consta ninguna participación."));
        }
        for (FichaAgrupacion.Participacion p : ficha.participaciones()) {
            Div panel = new Div();
            panel.addClassName("panel-blanco");
            panel.getStyle().set("margin-bottom", "16px");
            Div titulo = new Div(new H3(p.anio() + ": " + p.nombre()));
            if (p.detallePremio() != null) {
                titulo.add(Tarjetas.insigniaPremio(p.detallePremio()));
            }
            titulo.getStyle().set("display", "flex").set("gap", "12px").set("align-items", "center").set("flex-wrap", "wrap");
            panel.add(titulo,
                    new Paragraph("Puntuación media: " + Etiquetas.nota(p.puntuacionMedia())
                            + " (" + p.actuaciones() + (p.actuaciones() == 1 ? " actuación" : " actuaciones") + ")"));
            String componentes = p.componentes().stream()
                    .filter(c -> c.rol() == RolComponente.INTERPRETE)
                    .map(ComponenteResumen::nombreCompleto)
                    .collect(Collectors.joining(", "));
            panel.add(new Paragraph(new Span("Componentes: "), new Span(componentes.isEmpty() ? "no constan" : componentes)));
            seccion.add(panel);
        }
        add(seccion);
    }
}
