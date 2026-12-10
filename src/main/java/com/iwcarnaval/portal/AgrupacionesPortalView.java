package com.iwcarnaval.portal;

import com.iwcarnaval.agrupacion.Modalidad;
import com.iwcarnaval.archivo.ArchivoService;
import com.iwcarnaval.archivo.TarjetaAgrupacion;
import com.iwcarnaval.edicion.EdicionResumen;
import com.iwcarnaval.edicion.EdicionService;
import com.iwcarnaval.views.Etiquetas;
import com.vaadin.flow.component.button.Button;
import com.vaadin.flow.component.html.Div;
import com.vaadin.flow.component.select.Select;
import com.vaadin.flow.component.textfield.TextField;
import com.vaadin.flow.data.value.ValueChangeMode;
import com.vaadin.flow.router.PageTitle;
import com.vaadin.flow.router.Route;
import com.vaadin.flow.server.auth.AnonymousAllowed;

import java.util.EnumMap;
import java.util.Map;

/** Catálogo de agrupaciones con filtros visuales: modalidad, año, premiadas y búsqueda por nombre. */
@Route("agrupaciones")
@PageTitle("Agrupaciones | Carnaval de Cádiz")
@AnonymousAllowed
public class AgrupacionesPortalView extends Div {

    private final ArchivoService archivo;
    private final Map<Modalidad, Button> chipsModalidad = new EnumMap<>(Modalidad.class);
    private final Button todas = Tarjetas.chip("Todas", null, null);
    private final Button premiadas = Tarjetas.chip("Solo premiadas", "award", "premio");
    private final Select<Integer> anio = new Select<>();
    private final TextField busqueda = new TextField();
    private final Div rejilla = new Div();
    private Modalidad modalidad;
    private boolean soloPremiadas;

    public AgrupacionesPortalView(ArchivoService archivo, EdicionService ediciones) {
        this.archivo = archivo;
        add(Tarjetas.titulo("Agrupaciones", "Fichas de todas las agrupaciones inscritas, con su trayectoria y sus premios."));

        Div filtros = new Div(todas);
        filtros.addClassName("filtros");
        todas.addClickListener(e -> elegirModalidad(null));
        for (Modalidad m : Modalidad.values()) {
            Button chip = Tarjetas.chip(Etiquetas.modalidadPlural(m), com.iwcarnaval.views.Iconos.de(m),
                    "modalidad-" + Etiquetas.slug(m));
            chip.addClickListener(e -> elegirModalidad(m));
            chipsModalidad.put(m, chip);
            filtros.add(chip);
        }
        premiadas.addClickListener(e -> {
            soloPremiadas = !soloPremiadas;
            actualizar();
        });
        filtros.add(premiadas);

        anio.setLabel("Año");
        anio.setEmptySelectionAllowed(true);
        anio.setItems(ediciones.listar().stream().map(EdicionResumen::anio).toList());
        anio.addValueChangeListener(e -> actualizar());
        busqueda.setLabel("Buscar por nombre");
        busqueda.setClearButtonVisible(true);
        busqueda.setValueChangeMode(ValueChangeMode.LAZY);
        busqueda.addValueChangeListener(e -> actualizar());
        filtros.add(anio, busqueda);

        rejilla.addClassNames("rejilla", "col-3");
        add(filtros, rejilla);
        actualizar();
    }

    private void elegirModalidad(Modalidad nueva) {
        this.modalidad = nueva;
        actualizar();
    }

    private void actualizar() {
        Tarjetas.activar(todas, modalidad == null);
        chipsModalidad.forEach((m, chip) -> Tarjetas.activar(chip, m == modalidad));
        Tarjetas.activar(premiadas, soloPremiadas);
        rejilla.removeAll();
        var resultados = archivo.agrupaciones(modalidad, anio.getValue(), soloPremiadas, busqueda.getValue());
        if (resultados.isEmpty()) {
            rejilla.add(Tarjetas.vacio("No hay agrupaciones con esos filtros."));
            return;
        }
        for (TarjetaAgrupacion t : resultados) {
            rejilla.add(Tarjetas.tarjetaAgrupacion(t));
        }
    }
}
