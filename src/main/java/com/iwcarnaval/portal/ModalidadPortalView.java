package com.iwcarnaval.portal;

import com.iwcarnaval.agrupacion.Modalidad;
import com.iwcarnaval.archivo.ArchivoService;
import com.iwcarnaval.views.Etiquetas;
import com.iwcarnaval.views.Iconos;
import com.vaadin.flow.component.html.Div;
import com.vaadin.flow.component.html.H1;
import com.vaadin.flow.component.html.Paragraph;
import com.vaadin.flow.router.BeforeEvent;
import com.vaadin.flow.router.HasUrlParameter;
import com.vaadin.flow.router.PageTitle;
import com.vaadin.flow.router.Route;
import com.vaadin.flow.server.auth.AnonymousAllowed;

/** Página de una modalidad ({@code /modalidad/chirigota}): sus agrupaciones, con las premiadas señaladas. */
@Route("modalidad")
@PageTitle("Modalidad | Carnaval de Cádiz")
@AnonymousAllowed
public class ModalidadPortalView extends Div implements HasUrlParameter<String> {

    private final ArchivoService archivo;

    public ModalidadPortalView(ArchivoService archivo) {
        this.archivo = archivo;
    }

    @Override
    public void setParameter(BeforeEvent evento, String parametro) {
        Modalidad modalidad;
        try {
            modalidad = Modalidad.valueOf(parametro.toUpperCase());
        } catch (IllegalArgumentException e) {
            evento.forwardTo(AgrupacionesPortalView.class);
            return;
        }
        removeAll();
        var tarjetas = archivo.agrupaciones(modalidad, null, false, null);

        Div cabecera = new Div();
        cabecera.addClassNames("cabecera-ficha", "modalidad-" + Etiquetas.slug(modalidad));
        H1 titulo = new H1(Etiquetas.modalidadPlural(modalidad));
        Paragraph resumen = new Paragraph(tarjetas.size() + (tarjetas.size() == 1 ? " agrupación" : " agrupaciones")
                + " en el archivo");
        cabecera.add(Iconos.de(Iconos.de(modalidad)), new Div(titulo, resumen));
        add(cabecera);

        Div rejilla = new Div();
        rejilla.addClassNames("rejilla", "col-3");
        rejilla.getStyle().set("margin-top", "24px");
        if (tarjetas.isEmpty()) {
            rejilla.add(Tarjetas.vacio("Todavía no hay agrupaciones de esta modalidad."));
        }
        tarjetas.forEach(t -> rejilla.add(Tarjetas.tarjetaAgrupacion(t)));
        add(rejilla);
    }
}
