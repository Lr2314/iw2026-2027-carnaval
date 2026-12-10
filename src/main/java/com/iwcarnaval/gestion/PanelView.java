package com.iwcarnaval.gestion;

import com.iwcarnaval.actuacion.PuntuarView;
import com.iwcarnaval.agrupacion.EstadoInscripcion;
import com.iwcarnaval.agrupacion.InscripcionDetalleView;
import com.iwcarnaval.agrupacion.InscripcionResumen;
import com.iwcarnaval.agrupacion.InscripcionesView;
import com.iwcarnaval.views.Etiquetas;
import com.iwcarnaval.views.Iconos;
import com.vaadin.flow.component.UI;
import com.vaadin.flow.component.button.Button;
import com.vaadin.flow.component.html.Div;
import com.vaadin.flow.component.html.Span;
import com.vaadin.flow.router.BeforeEnterEvent;
import com.vaadin.flow.router.BeforeEnterObserver;
import com.vaadin.flow.router.PageTitle;
import com.vaadin.flow.router.Route;
import com.vaadin.flow.spring.security.AuthenticationContext;
import jakarta.annotation.security.RolesAllowed;

/**
 * Panel de gestión: indicadores de la edición en curso y lista de inscripciones que requieren atención.
 * Cada rol aterriza en su pantalla: el jurado en «Puntuar» y las agrupaciones en su inscripción.
 */
@Route("gestion")
@PageTitle("Panel | Gestión del concurso")
@RolesAllowed({"MUNICIPAL", "AGRUPACION", "JURADO"})
public class PanelView extends PaginaGestion implements BeforeEnterObserver {

    private final AuthenticationContext authentication;
    private final PanelService panel;

    public PanelView(PanelService panel, AuthenticationContext authentication) {
        super("Panel", "Estado de la edición en curso y tareas pendientes.");
        this.panel = panel;
        this.authentication = authentication;
    }

    @Override
    public void beforeEnter(BeforeEnterEvent evento) {
        if (!authentication.hasRole("MUNICIPAL")) {
            evento.forwardTo(authentication.hasRole("JURADO") ? PuntuarView.class : InscripcionesView.class);
            return;
        }
        construir();
    }

    private void construir() {
        ResumenPanel r = panel.resumen();
        if (r.edicion() == null) {
            add(tarjeta(null, new Span("No hay ninguna edición abierta. Convoca una desde Ediciones.")));
            return;
        }
        long inscritas = r.inscripcionesPorEstado().get(EstadoInscripcion.INSCRITA);
        long borradores = r.inscripcionesPorEstado().get(EstadoInscripcion.BORRADOR);
        long subsanacion = r.inscripcionesPorEstado().get(EstadoInscripcion.SUBSANACION_PENDIENTE);
        Div indicadores = new Div(
                indicador("clipboard-check", "Inscritas en " + r.edicion().anio(), inscritas, "ok"),
                indicador("file-text", "En borrador", borradores, borradores > 0 ? "alerta" : ""),
                indicador("circle-alert", "Subsanación pendiente", subsanacion, subsanacion > 0 ? "alerta" : ""),
                indicador("calendar-days", "Actuaciones programadas", r.actuacionesProgramadas(), ""),
                indicador("music-2", "Repertorio incompleto", r.actuacionesConRepertorioIncompleto(),
                        r.actuacionesConRepertorioIncompleto() > 0 ? "alerta" : ""),
                indicador("award", "Agrupaciones premiadas", r.agrupacionesPremiadas(), "oro"));
        indicadores.addClassName("indicadores");
        add(indicadores);

        Div lista = new Div();
        if (r.requierenAtencion().isEmpty()) {
            lista.add(new Span("No hay inscripciones pendientes de completar."));
        }
        for (InscripcionResumen i : r.requierenAtencion()) {
            Button abrir = new Button("Abrir", Iconos.de("arrow-right"),
                    e -> UI.getCurrent().navigate(InscripcionDetalleView.class, i.id().toString()));
            Span nombre = new Span(i.nombre() + " (" + Etiquetas.modalidad(i.modalidad()) + ")");
            nombre.getStyle().set("font-weight", "700").set("flex", "1");
            Div fila = new Div(nombre, estado(i.estado()), abrir);
            fila.getStyle().set("display", "flex").set("align-items", "center").set("gap", "12px")
                    .set("padding", "8px 0").set("border-bottom", "1px solid #eef1f7");
            lista.add(fila);
        }
        add(tarjeta("Inscripciones que requieren atención", lista));
    }

    private static Div indicador(String icono, String etiqueta, long cifra, String clase) {
        Div cifraDiv = new Div(new Span(String.valueOf(cifra)));
        cifraDiv.addClassName("cifra");
        Div texto = new Div(Iconos.de(icono), new Span(etiqueta));
        texto.addClassName("etiqueta");
        Div div = new Div(cifraDiv, texto);
        div.addClassName("indicador");
        if (!clase.isEmpty()) {
            div.addClassName(clase);
        }
        return div;
    }
}
