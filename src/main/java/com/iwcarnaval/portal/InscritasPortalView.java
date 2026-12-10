package com.iwcarnaval.portal;

import com.iwcarnaval.agrupacion.Modalidad;
import com.iwcarnaval.archivo.ArchivoService;
import com.iwcarnaval.edicion.EdicionResumen;
import com.iwcarnaval.edicion.EdicionService;
import com.iwcarnaval.views.Etiquetas;
import com.vaadin.flow.component.html.Div;
import com.vaadin.flow.component.html.H2;
import com.vaadin.flow.component.select.Select;
import com.vaadin.flow.router.PageTitle;
import com.vaadin.flow.router.Route;
import com.vaadin.flow.server.auth.AnonymousAllowed;

import java.util.List;

/** Agrupaciones inscritas en una edición, agrupadas por modalidad. */
@Route("inscritas")
@PageTitle("Inscritas | Carnaval de Cádiz")
@AnonymousAllowed
public class InscritasPortalView extends Div {

    private final ArchivoService archivo;
    private final Select<EdicionResumen> edicion = new Select<>();
    private final Div contenido = new Div();

    public InscritasPortalView(ArchivoService archivo, EdicionService ediciones) {
        this.archivo = archivo;
        add(Tarjetas.titulo("Agrupaciones inscritas", "Listado de agrupaciones con la inscripción presentada y completa."));
        edicion.setLabel("Edición");
        edicion.setItemLabelGenerator(e -> String.valueOf(e.anio()));
        List<EdicionResumen> todas = ediciones.listar();
        edicion.setItems(todas);
        edicion.addValueChangeListener(e -> actualizar());
        Div filtros = new Div(edicion);
        filtros.addClassName("filtros");
        add(filtros, contenido);
        todas.stream().filter(e -> !e.cerrada()).findFirst().or(() -> todas.stream().findFirst())
                .ifPresent(edicion::setValue);
    }

    private void actualizar() {
        contenido.removeAll();
        if (edicion.getValue() == null) {
            return;
        }
        boolean hayAlguna = false;
        for (Modalidad m : Modalidad.values()) {
            var tarjetas = archivo.agrupaciones(m, edicion.getValue().anio(), false, null);
            if (tarjetas.isEmpty()) {
                continue;
            }
            hayAlguna = true;
            Div seccion = new Div(new H2(Etiquetas.modalidadPlural(m)));
            seccion.addClassName("seccion");
            Div rejilla = new Div();
            rejilla.addClassNames("rejilla", "col-3");
            tarjetas.forEach(t -> rejilla.add(Tarjetas.tarjetaAgrupacion(t)));
            seccion.add(rejilla);
            contenido.add(seccion);
        }
        if (!hayAlguna) {
            contenido.add(Tarjetas.vacio("Todavía no hay agrupaciones inscritas en esta edición."));
        }
    }
}
