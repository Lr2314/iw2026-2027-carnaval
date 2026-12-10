package com.iwcarnaval.portal;

import com.iwcarnaval.actuacion.PiezaResumen;
import com.iwcarnaval.actuacion.RepertorioService;
import com.iwcarnaval.actuacion.TipoPieza;
import com.iwcarnaval.views.Etiquetas;
import com.iwcarnaval.views.Iconos;
import com.vaadin.flow.component.button.Button;
import com.vaadin.flow.component.dialog.Dialog;
import com.vaadin.flow.component.html.Div;
import com.vaadin.flow.component.html.Paragraph;
import com.vaadin.flow.component.html.Span;
import com.vaadin.flow.component.textfield.TextField;
import com.vaadin.flow.data.value.ValueChangeMode;
import com.vaadin.flow.router.PageTitle;
import com.vaadin.flow.router.Route;
import com.vaadin.flow.router.RouterLink;
import com.vaadin.flow.server.auth.AnonymousAllowed;

import java.util.EnumMap;
import java.util.Map;

/** Repertorio: letras con su contexto, filtrables por tipo de pieza, autor o premio. */
@Route("repertorio")
@PageTitle("Repertorio | Carnaval de Cádiz")
@AnonymousAllowed
public class RepertorioPortalView extends Div {

    private final RepertorioService repertorio;
    private final Map<TipoPieza, Button> chipsTipo = new EnumMap<>(TipoPieza.class);
    private final Button todos = Tarjetas.chip("Todos", null, null);
    private final Button premiadas = Tarjetas.chip("Solo premiadas", "award", "premio");
    private final TextField busqueda = new TextField("Buscar por título o autor");
    private final Div lista = new Div();
    private TipoPieza tipo;
    private boolean soloPremiadas;

    public RepertorioPortalView(RepertorioService repertorio) {
        this.repertorio = repertorio;
        add(Tarjetas.titulo("Repertorio", "Letras publicadas con su contexto: tipo de pieza, autor y agrupaciones que la interpretaron."));

        Div filtros = new Div(todos);
        filtros.addClassName("filtros");
        todos.addClickListener(e -> elegir(null));
        for (TipoPieza t : TipoPieza.values()) {
            Button chip = Tarjetas.chip(Etiquetas.tipoPieza(t), null, null);
            chip.addClickListener(e -> elegir(t));
            chipsTipo.put(t, chip);
            filtros.add(chip);
        }
        premiadas.addClickListener(e -> {
            soloPremiadas = !soloPremiadas;
            actualizar();
        });
        busqueda.setClearButtonVisible(true);
        busqueda.setValueChangeMode(ValueChangeMode.LAZY);
        busqueda.addValueChangeListener(e -> actualizar());
        filtros.add(premiadas, busqueda);
        add(filtros, lista);
        actualizar();
    }

    private void elegir(TipoPieza nuevo) {
        this.tipo = nuevo;
        actualizar();
    }

    private void actualizar() {
        Tarjetas.activar(todos, tipo == null);
        chipsTipo.forEach((t, chip) -> Tarjetas.activar(chip, t == tipo));
        Tarjetas.activar(premiadas, soloPremiadas);
        lista.removeAll();
        var piezas = repertorio.buscar(busqueda.getValue(), tipo, soloPremiadas);
        if (piezas.isEmpty()) {
            lista.add(Tarjetas.vacio("No hay piezas con esos filtros."));
            return;
        }
        piezas.forEach(p -> lista.add(fila(p)));
    }

    private Div fila(PiezaResumen p) {
        Div datos = new Div();
        datos.addClassName("grande");
        Span titulo = new Span(p.titulo());
        titulo.getStyle().set("font-weight", "800").set("color", "var(--c-marino)");
        Div meta = new Div();
        meta.getStyle().set("color", "var(--c-suave)").set("font-size", ".88rem");
        if (p.autorId() != null) {
            RouterLink autor = new RouterLink();
            autor.setRoute(AutorPortalView.class, p.autorId().toString());
            autor.add(new Span("Letra de " + p.autor()));
            autor.getStyle().set("text-decoration", "underline");
            meta.add(autor);
        } else {
            meta.add(new Span("Autoría desconocida"));
        }
        if (!p.interpretaciones().isEmpty()) {
            meta.add(new Span(". Interpretada por " + String.join(", ", p.interpretaciones())));
        }
        datos.add(titulo, meta);

        Div fila = new Div(Tarjetas.pildora(Etiquetas.tipoPieza(p.tipo()), true), datos);
        fila.addClassName("fila-lista");
        if (p.tienePremio()) {
            fila.add(Tarjetas.insigniaPremio(p.detallePremio()));
        }
        Button ver = new Button("Ver letra", Iconos.de("file-text"), e -> abrir(p));
        fila.add(ver);
        return fila;
    }

    private void abrir(PiezaResumen pieza) {
        Dialog dialogo = new Dialog();
        dialogo.setHeaderTitle(pieza.titulo());
        Div contenido = new Div();
        contenido.add(new Paragraph(Etiquetas.tipoPieza(pieza.tipo())
                + (pieza.autor() == null ? "" : ". Letra de " + pieza.autor())
                + (pieza.musica() == null || pieza.musica().isBlank() ? "" : ". Música: " + pieza.musica())));
        if (pieza.tienePremio()) {
            contenido.add(Tarjetas.insigniaPremio(pieza.detallePremio()));
        }
        Div letra = new Div(new Span(pieza.letra() == null || pieza.letra().isBlank() ? "Letra no disponible." : pieza.letra()));
        letra.addClassName("letra");
        letra.getStyle().set("margin-top", "12px");
        contenido.add(letra);
        if (pieza.estribillo() != null && !pieza.estribillo().isBlank()) {
            Div estribillo = new Div(new Span("Estribillo: " + pieza.estribillo()));
            estribillo.addClassName("letra");
            estribillo.getStyle().set("margin-top", "12px");
            contenido.add(estribillo);
        }
        dialogo.add(contenido);
        dialogo.setWidth("560px");
        dialogo.getFooter().add(new Button("Cerrar", e -> dialogo.close()));
        dialogo.open();
    }
}
