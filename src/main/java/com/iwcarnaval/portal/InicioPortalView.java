package com.iwcarnaval.portal;

import com.iwcarnaval.actuacion.ActuacionResumen;
import com.iwcarnaval.agrupacion.Modalidad;
import com.iwcarnaval.archivo.ArchivoService;
import com.iwcarnaval.edicion.EdicionResumen;
import com.iwcarnaval.edicion.EdicionService;
import com.iwcarnaval.edicion.Fase;
import com.iwcarnaval.edicion.JornadaResumen;
import com.iwcarnaval.views.Etiquetas;
import com.iwcarnaval.views.Iconos;
import com.vaadin.flow.component.Component;
import com.vaadin.flow.component.html.Div;
import com.vaadin.flow.component.html.H1;
import com.vaadin.flow.component.html.H2;
import com.vaadin.flow.component.html.H3;
import com.vaadin.flow.component.html.Paragraph;
import com.vaadin.flow.component.html.Span;
import com.vaadin.flow.router.PageTitle;
import com.vaadin.flow.router.Route;
import com.vaadin.flow.router.RouterLink;
import com.vaadin.flow.server.auth.AnonymousAllowed;

import java.time.LocalDate;
import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.stream.Collectors;

/**
 * Portada del portal: banda destacada con el orden de actuación, bloques de color por modalidad,
 * accesos rápidos, calendario del concurso por fases y agrupaciones premiadas.
 */
@Route("")
@PageTitle("Carnaval de Cádiz | Concurso y archivo")
@AnonymousAllowed
public class InicioPortalView extends Div {

    public InicioPortalView(EdicionService ediciones, ArchivoService archivo) {
        Optional<EdicionResumen> enCurso = ediciones.enCurso();
        add(hero(enCurso, archivo));
        enCurso.ifPresent(e -> {
            add(tituloSeccion("Fichas por modalidad"));
            add(modalidades(e, archivo));
            add(accesos(e));
            add(calendario(e, ediciones));
        });
        add(premiadas(archivo));
        add(secciones());
    }

    private Component hero(Optional<EdicionResumen> enCurso, ArchivoService archivo) {
        Div texto = new Div();
        Fase fase = null;
        if (enCurso.isPresent()) {
            fase = archivo.programa(enCurso.get().id()).stream()
                    .min(Comparator.comparing(ActuacionResumen::fecha)).map(ActuacionResumen::fase).orElse(null);
        }
        H1 titulo;
        Paragraph descripcion;
        RouterLink boton = new RouterLink();
        boton.addClassName("boton-claro");
        if (fase != null) {
            titulo = new H1("Orden de actuación " + Etiquetas.fase(fase) + " " + enCurso.get().anio());
            descripcion = new Paragraph("Consulta qué día y en qué orden actúa cada agrupación en la fase de "
                    + Etiquetas.fase(fase).toLowerCase() + " del concurso.");
            boton.setRoute(OrdenActuacionPortalView.class);
            boton.add(new Span("Ver orden de actuación"), Iconos.de("arrow-right"));
        } else {
            titulo = new H1("Memoria del Carnaval de Cádiz");
            descripcion = new Paragraph("Agrupaciones, repertorio, autores y premios de todas las ediciones del concurso.");
            boton.setRoute(ArchivoPortalView.class);
            boton.add(new Span("Explorar el archivo"), Iconos.de("arrow-right"));
        }
        texto.add(Tarjetas.pildora(fase != null ? Etiquetas.fase(fase) : "Archivo", false), titulo, descripcion, boton);
        Div hero = new Div(Iconos.de("file-text"), texto);
        hero.addClassName("hero");
        return hero;
    }

    private Component tituloSeccion(String texto) {
        H2 h2 = new H2(texto);
        Div div = new Div(h2);
        div.addClassName("seccion");
        return div;
    }

    private Component modalidades(EdicionResumen edicion, ArchivoService archivo) {
        Map<Modalidad, Long> cuenta = archivo.contarPorModalidad(edicion.anio());
        Div rejilla = new Div();
        rejilla.addClassNames("rejilla", "col-4");
        for (Modalidad m : Modalidad.values()) {
            long n = cuenta.getOrDefault(m, 0L);
            rejilla.add(Tarjetas.bloqueModalidad(m, n + (n == 1 ? " agrupación inscrita" : " agrupaciones inscritas")));
        }
        return rejilla;
    }

    private Component accesos(EdicionResumen edicion) {
        Div rejilla = new Div();
        rejilla.addClassNames("rejilla", "col-2");
        rejilla.getStyle().set("margin-top", "16px");
        rejilla.add(barraOscura("clipboard-list", "Inscritas " + edicion.anio(),
                "Listado de agrupaciones inscritas en el concurso", InscritasPortalView.class),
                barraOscura("award", "Premiados", "Agrupaciones y piezas con premio", PremiadosPortalView.class));
        return rejilla;
    }

    private RouterLink barraOscura(String icono, String titulo, String sub, Class<? extends Component> destino) {
        RouterLink link = new RouterLink();
        link.setRoute(destino);
        link.addClassName("barra-oscura");
        Span t = new Span(titulo);
        t.getStyle().set("display", "block").set("font-weight", "800");
        Span s = new Span(sub);
        s.addClassName("sub");
        link.add(Iconos.de(icono), new Div(t, s));
        return link;
    }

    private Component calendario(EdicionResumen edicion, EdicionService ediciones) {
        List<JornadaResumen> jornadas = ediciones.jornadasDe(edicion.id());
        Div panel = new Div();
        panel.addClassName("panel-blanco");
        panel.getStyle().set("margin-top", "24px");
        panel.add(Tarjetas.pildora("Concurso " + edicion.anio(), false), new H3("Calendario del concurso"));
        if (jornadas.isEmpty()) {
            panel.add(new Paragraph("Las fechas se publicarán próximamente."));
        } else {
            Div tabla = new Div();
            Map<Fase, List<JornadaResumen>> porFase = jornadas.stream()
                    .collect(Collectors.groupingBy(JornadaResumen::fase));
            StringBuilder filas = new StringBuilder("<table class=\"tabla-fases\"><tbody>");
            for (Fase fase : Fase.values()) {
                List<JornadaResumen> grupo = porFase.get(fase);
                if (grupo != null) {
                    filas.append("<tr><th scope=\"row\">").append(Etiquetas.fase(fase)).append("</th><td>")
                            .append(rango(grupo)).append("</td></tr>");
                }
            }
            filas.append("</tbody></table>");
            tabla.getElement().setProperty("innerHTML", filas.toString());
            panel.add(tabla);
        }
        RouterLink boton = new RouterLink();
        boton.setRoute(OrdenActuacionPortalView.class);
        boton.addClassName("boton");
        boton.add(new Span("Orden de actuación completo"), Iconos.de("arrow-right"));
        panel.add(boton);
        return panel;
    }

    private static String rango(List<JornadaResumen> grupo) {
        LocalDate desde = grupo.stream().map(JornadaResumen::fecha).min(LocalDate::compareTo).orElseThrow();
        LocalDate hasta = grupo.stream().map(JornadaResumen::fecha).max(LocalDate::compareTo).orElseThrow();
        if (desde.equals(hasta)) {
            return Etiquetas.fechaCorta(desde);
        }
        String mesHasta = Etiquetas.fechaCorta(hasta);
        return desde.getMonth() == hasta.getMonth()
                ? desde.getDayOfMonth() + " al " + mesHasta
                : Etiquetas.fechaCorta(desde) + " al " + mesHasta;
    }

    private Component premiadas(ArchivoService archivo) {
        var tarjetas = archivo.agrupaciones(null, null, true, null);
        Div seccion = new Div();
        seccion.addClassName("seccion");
        if (tarjetas.isEmpty()) {
            return seccion;
        }
        H2 titulo = new H2("Agrupaciones premiadas");
        Div rejilla = new Div();
        rejilla.addClassNames("rejilla", "col-4");
        tarjetas.stream().limit(4).forEach(t -> rejilla.add(Tarjetas.tarjetaAgrupacion(t)));
        seccion.add(titulo, rejilla);
        return seccion;
    }

    private Component secciones() {
        Div seccion = new Div();
        seccion.addClassName("seccion");
        seccion.add(new H2("Explora el Carnaval"));
        Div rejilla = new Div();
        rejilla.addClassNames("rejilla", "col-4");
        rejilla.add(acceso("users", "Agrupaciones", "Fichas de comparsas, chirigotas, coros y cuartetos.", AgrupacionesPortalView.class),
                acceso("music-2", "Repertorio", "Letras, tipos de pieza y quién las interpretó.", RepertorioPortalView.class),
                acceso("feather", "Autores", "Quién escribe el Carnaval y qué ha escrito.", AutoresPortalView.class),
                acceso("archive", "Archivo", "Todas las ediciones y sus resultados.", ArchivoPortalView.class));
        seccion.add(rejilla);
        return seccion;
    }

    private RouterLink acceso(String icono, String titulo, String texto, Class<? extends Component> destino) {
        RouterLink link = new RouterLink();
        link.setRoute(destino);
        link.addClassName("tarjeta-acceso");
        H3 h3 = new H3(titulo);
        Paragraph p = new Paragraph(texto);
        Span mas = new Span(new Span("Entrar"), Iconos.de("arrow-right"));
        mas.addClassName("mas");
        link.add(Iconos.de(icono), h3, p, mas);
        return link;
    }
}
