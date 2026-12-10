package com.iwcarnaval.portal;

import com.iwcarnaval.actuacion.ActuacionResumen;
import com.iwcarnaval.agrupacion.InscripcionResumen;
import com.iwcarnaval.agrupacion.Modalidad;
import com.iwcarnaval.archivo.ArchivoService;
import com.iwcarnaval.common.Nota;
import com.iwcarnaval.edicion.EdicionResumen;
import com.iwcarnaval.edicion.EdicionService;
import com.iwcarnaval.views.Etiquetas;
import com.iwcarnaval.views.Iconos;
import com.vaadin.flow.component.button.Button;
import com.vaadin.flow.component.html.Div;
import com.vaadin.flow.component.html.H2;
import com.vaadin.flow.component.html.Span;
import com.vaadin.flow.router.PageTitle;
import com.vaadin.flow.router.Route;
import com.vaadin.flow.router.RouterLink;
import com.vaadin.flow.server.auth.AnonymousAllowed;

import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;

/** Archivo histórico: una edición cada vez, con sus participantes por modalidad, su puntuación y sus premios. */
@Route("archivo")
@PageTitle("Archivo | Carnaval de Cádiz")
@AnonymousAllowed
public class ArchivoPortalView extends Div {

    private final ArchivoService archivo;
    private final Div contenido = new Div();
    private final Map<Integer, Button> chips = new LinkedHashMap<>();
    private final Map<Integer, EdicionResumen> porAnio = new HashMap<>();

    public ArchivoPortalView(ArchivoService archivo, EdicionService ediciones) {
        this.archivo = archivo;
        add(Tarjetas.titulo("Archivo histórico", "Todas las ediciones del concurso: quién participó, con qué puntuación y qué premios recibió."));
        Div filtros = new Div();
        filtros.addClassName("filtros");
        for (EdicionResumen e : ediciones.listar()) {
            porAnio.put(e.anio(), e);
            Button chip = Tarjetas.chip(String.valueOf(e.anio()), e.cerrada() ? "archive" : "calendar-days", null);
            chip.addClickListener(ev -> mostrar(e.anio()));
            chips.put(e.anio(), chip);
            filtros.add(chip);
        }
        add(filtros, contenido);
        chips.keySet().stream().findFirst().ifPresentOrElse(this::mostrar,
                () -> contenido.add(Tarjetas.vacio("El archivo todavía está vacío.")));
    }

    private void mostrar(int anio) {
        chips.forEach((a, chip) -> Tarjetas.activar(chip, a == anio));
        contenido.removeAll();
        Map<UUID, Nota> notas = new HashMap<>();
        for (ActuacionResumen a : archivo.resultados(porAnio.get(anio).id())) {
            if (a.puntuacionTotal() != null) {
                notas.merge(a.inscripcionId(), a.puntuacionTotal(), (x, y) -> x.compareTo(y) >= 0 ? x : y);
            }
        }
        List<InscripcionResumen> participantes = archivo.buscarParticipaciones(anio, null, null);
        if (participantes.isEmpty()) {
            contenido.add(Tarjetas.vacio("No constan participantes en esta edición."));
            return;
        }
        for (Modalidad m : Modalidad.values()) {
            var delGrupo = participantes.stream().filter(p -> p.modalidad() == m).toList();
            if (delGrupo.isEmpty()) {
                continue;
            }
            Div seccion = new Div(new H2(Etiquetas.modalidadPlural(m)));
            seccion.addClassName("seccion");
            for (InscripcionResumen p : delGrupo) {
                RouterLink fila = new RouterLink();
                fila.setRoute(AgrupacionPortalView.class, p.agrupacionId().toString());
                fila.addClassNames("fila-lista", "modalidad-" + Etiquetas.slug(m));
                Span nombre = new Span(p.nombre());
                nombre.getStyle().set("font-weight", "800");
                Span sub = new Span(p.localidad() == null ? "" : p.localidad());
                sub.getStyle().set("display", "block").set("color", "var(--c-suave)");
                Div datos = new Div(nombre, sub);
                datos.addClassName("grande");
                fila.add(Iconos.de(Iconos.de(m)), datos);
                if (p.tienePremio()) {
                    fila.add(Tarjetas.insigniaPremio(p.detallePremio()));
                }
                Span nota = new Span(Etiquetas.nota(notas.get(p.id())));
                nota.getStyle().set("font-weight", "800").set("min-width", "3.5rem").set("text-align", "right");
                fila.add(nota);
                seccion.add(fila);
            }
            contenido.add(seccion);
        }
    }
}
