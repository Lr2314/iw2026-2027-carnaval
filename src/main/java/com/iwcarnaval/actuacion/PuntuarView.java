package com.iwcarnaval.actuacion;

import com.iwcarnaval.common.BusinessException;
import com.iwcarnaval.common.Nota;
import com.iwcarnaval.edicion.EdicionResumen;
import com.iwcarnaval.edicion.EdicionService;
import com.iwcarnaval.gestion.PaginaGestion;
import com.iwcarnaval.jurado.JuradoResumen;
import com.iwcarnaval.jurado.JuradoService;
import com.iwcarnaval.views.Avisos;
import com.iwcarnaval.views.Etiquetas;
import com.vaadin.flow.component.button.Button;
import com.vaadin.flow.component.button.ButtonVariant;
import com.vaadin.flow.component.dialog.Dialog;
import com.vaadin.flow.component.grid.Grid;
import com.vaadin.flow.component.html.Span;
import com.vaadin.flow.component.orderedlayout.VerticalLayout;
import com.vaadin.flow.component.select.Select;
import com.vaadin.flow.component.textfield.BigDecimalField;
import com.vaadin.flow.component.textfield.TextArea;
import com.vaadin.flow.router.PageTitle;
import com.vaadin.flow.router.Route;
import com.vaadin.flow.spring.security.AuthenticationContext;
import jakarta.annotation.security.RolesAllowed;

import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.UUID;

/**
 * Pantalla del jurado: registro de puntuaciones. El jurado se identifica por la sesión iniciada. La validación
 * del campo ayuda al usuario; las reglas (0 a 10, una nota por actuación y repertorio completo) las aplica el negocio.
 */
@Route("gestion/puntuar")
@PageTitle("Puntuar | Gestión del concurso")
@RolesAllowed("JURADO")
public class PuntuarView extends PaginaGestion {

    private final PuntuacionService puntuaciones;
    private final Optional<JuradoResumen> jurado;
    private final Select<EdicionResumen> edicion = new Select<>();
    private final Grid<ActuacionResumen> grid = new Grid<>();
    private Map<UUID, Nota> misNotas = Map.of();

    public PuntuarView(PuntuacionService puntuaciones, JuradoService juradoService, EdicionService ediciones,
                       AuthenticationContext authentication) {
        super("Puntuar actuaciones", "Registra tu nota de cada actuación, de 0 a 10. Cada actuación se puntúa una sola vez.");
        this.puntuaciones = puntuaciones;
        this.jurado = authentication.getPrincipalName().flatMap(juradoService::deUsuario);

        edicion.setLabel("Edición");
        edicion.setItemLabelGenerator(e -> String.valueOf(e.anio()));
        List<EdicionResumen> abiertas = ediciones.listar().stream().filter(e -> !e.cerrada()).toList();
        edicion.setItems(abiertas);
        edicion.addValueChangeListener(e -> refrescar());

        grid.addColumn(a -> Etiquetas.fecha(a.fecha())).setHeader("Fecha");
        grid.addColumn(a -> Etiquetas.fase(a.fase())).setHeader("Fase");
        grid.addColumn(a -> a.orden() == null ? "-" : a.orden()).setHeader("Orden");
        grid.addColumn(ActuacionResumen::agrupacion).setHeader("Agrupación");
        grid.addColumn(a -> Etiquetas.modalidad(a.modalidad())).setHeader("Modalidad");
        grid.addColumn(a -> Etiquetas.nota(misNotas.get(a.id()))).setHeader("Mi nota");
        grid.addComponentColumn(a -> {
            Button puntuar = new Button("Puntuar", e -> abrir(a));
            puntuar.addThemeVariants(ButtonVariant.PRIMARY);
            puntuar.setEnabled(!misNotas.containsKey(a.id()) && a.repertorioCompleto());
            if (!a.repertorioCompleto()) {
                puntuar.getElement().setAttribute("title", "El repertorio no cumple las bases");
            }
            return puntuar;
        }).setHeader("");

        add(tarjeta(null, edicion, grid));
        if (jurado.isEmpty()) {
            add(tarjeta(null, new Span("Tu cuenta no está dada de alta como miembro del jurado.")));
        }
        abiertas.stream().findFirst().ifPresent(edicion::setValue);
    }

    private void abrir(ActuacionResumen actuacion) {
        Dialog dialogo = new Dialog();
        dialogo.setHeaderTitle("Puntuar a «" + actuacion.agrupacion() + "»");
        BigDecimalField nota = new BigDecimalField("Nota (0 a 10)");
        nota.setRequiredIndicatorVisible(true);
        TextArea observaciones = new TextArea("Observaciones");
        Button guardar = new Button("Guardar nota", e -> {
            if (jurado.isEmpty() || nota.getValue() == null) {
                Avisos.error("Indica la nota");
                return;
            }
            try {
                puntuaciones.puntuar(actuacion.id(), jurado.get().id(), nota.getValue(), observaciones.getValue());
                Avisos.exito("Nota registrada");
                dialogo.close();
                refrescar();
            } catch (BusinessException ex) {
                Avisos.error(ex.getMessage());
            }
        });
        guardar.addThemeVariants(ButtonVariant.PRIMARY);
        dialogo.add(new VerticalLayout(nota, observaciones));
        dialogo.getFooter().add(new Button("Cancelar", e -> dialogo.close()), guardar);
        dialogo.open();
    }

    private void refrescar() {
        if (edicion.getValue() == null) {
            return;
        }
        UUID edicionId = edicion.getValue().id();
        misNotas = jurado.map(j -> puntuaciones.notasDelJurado(j.id(), edicionId)).orElse(Map.of());
        grid.setItems(puntuaciones.deEdicion(edicionId));
    }
}
