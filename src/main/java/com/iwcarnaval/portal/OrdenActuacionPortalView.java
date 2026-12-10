package com.iwcarnaval.portal;

import com.iwcarnaval.actuacion.ActuacionResumen;
import com.iwcarnaval.archivo.ArchivoService;
import com.iwcarnaval.edicion.EdicionResumen;
import com.iwcarnaval.edicion.EdicionService;
import com.iwcarnaval.edicion.Fase;
import com.iwcarnaval.views.Etiquetas;
import com.vaadin.flow.component.button.Button;
import com.vaadin.flow.component.html.Div;
import com.vaadin.flow.component.html.H3;
import com.vaadin.flow.component.html.Span;
import com.vaadin.flow.component.select.Select;
import com.vaadin.flow.router.PageTitle;
import com.vaadin.flow.router.Route;
import com.vaadin.flow.router.RouterLink;
import com.vaadin.flow.server.auth.AnonymousAllowed;

import java.time.LocalDate;
import java.util.Comparator;
import java.util.EnumMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

/** Orden de actuación: qué día y en qué orden actúa cada agrupación, por fase del concurso. */
@Route("orden-actuacion")
@PageTitle("Orden de actuación | Carnaval de Cádiz")
@AnonymousAllowed
public class OrdenActuacionPortalView extends Div {

    private final ArchivoService archivo;
    private final Select<EdicionResumen> edicion = new Select<>();
    private final Button todas = Tarjetas.chip("Todas las fases", null, null);
    private final Map<Fase, Button> chips = new EnumMap<>(Fase.class);
    private final Div contenido = new Div();
    private Fase fase;

    public OrdenActuacionPortalView(ArchivoService archivo, EdicionService ediciones) {
        this.archivo = archivo;
        add(Tarjetas.titulo("Orden de actuación", "Consulta qué día y en qué orden actúa cada agrupación en el concurso."));

        edicion.setLabel("Edición");
        edicion.setItemLabelGenerator(e -> String.valueOf(e.anio()));
        List<EdicionResumen> todasEdiciones = ediciones.listar();
        edicion.setItems(todasEdiciones);
        edicion.addValueChangeListener(e -> actualizar());

        Div filtros = new Div(edicion, todas);
        filtros.addClassName("filtros");
        todas.addClickListener(e -> elegir(null));
        for (Fase f : Fase.values()) {
            Button chip = Tarjetas.chip(Etiquetas.fase(f), null, null);
            chip.addClickListener(e -> elegir(f));
            chips.put(f, chip);
            filtros.add(chip);
        }
        add(filtros, contenido);
        todasEdiciones.stream().filter(e -> !e.cerrada()).findFirst().or(() -> todasEdiciones.stream().findFirst())
                .ifPresent(edicion::setValue);
        actualizar();
    }

    private void elegir(Fase nueva) {
        this.fase = nueva;
        actualizar();
    }

    private void actualizar() {
        Tarjetas.activar(todas, fase == null);
        chips.forEach((f, chip) -> Tarjetas.activar(chip, f == fase));
        contenido.removeAll();
        if (edicion.getValue() == null) {
            contenido.add(Tarjetas.vacio("No hay ediciones."));
            return;
        }
        Map<LocalDate, List<ActuacionResumen>> porDia = archivo.programa(edicion.getValue().id()).stream()
                .filter(a -> fase == null || a.fase() == fase)
                .sorted(Comparator.comparing(ActuacionResumen::fecha)
                        .thenComparing(a -> a.orden() == null ? Integer.MAX_VALUE : a.orden()))
                .collect(Collectors.groupingBy(ActuacionResumen::fecha, LinkedHashMap::new, Collectors.toList()));
        if (porDia.isEmpty()) {
            contenido.add(Tarjetas.vacio("Todavía no hay actuaciones programadas para esa selección."));
            return;
        }
        porDia.forEach((dia, lista) -> {
            Div jornada = new Div(new H3(Etiquetas.fecha(dia) + ". " + Etiquetas.fase(lista.get(0).fase())));
            jornada.addClassName("jornada");
            for (ActuacionResumen a : lista) {
                RouterLink fila = new RouterLink();
                fila.setRoute(AgrupacionPortalView.class, a.agrupacionId().toString());
                fila.addClassNames("fila-lista", "modalidad-" + Etiquetas.slug(a.modalidad()));
                Span nombre = new Span(a.agrupacion());
                nombre.getStyle().set("font-weight", "800");
                Div datos = new Div(nombre);
                datos.addClassName("grande");
                fila.add(Tarjetas.orden(a.orden()), datos, Tarjetas.pildora(Etiquetas.modalidad(a.modalidad()), false));
                jornada.add(fila);
            }
            contenido.add(jornada);
        });
    }
}
