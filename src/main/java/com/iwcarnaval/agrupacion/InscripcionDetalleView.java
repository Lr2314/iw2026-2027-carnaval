package com.iwcarnaval.agrupacion;

import com.iwcarnaval.common.BusinessException;
import com.iwcarnaval.common.Nif;
import com.iwcarnaval.gestion.PaginaGestion;
import com.iwcarnaval.views.Avisos;
import com.iwcarnaval.views.Etiquetas;
import com.iwcarnaval.views.Iconos;
import com.vaadin.flow.component.Component;
import com.vaadin.flow.component.UI;
import com.vaadin.flow.component.button.Button;
import com.vaadin.flow.component.button.ButtonVariant;
import com.vaadin.flow.component.checkbox.Checkbox;
import com.vaadin.flow.component.combobox.ComboBox;
import com.vaadin.flow.component.combobox.MultiSelectComboBox;
import com.vaadin.flow.component.confirmdialog.ConfirmDialog;
import com.vaadin.flow.component.datepicker.DatePicker;
import com.vaadin.flow.component.dialog.Dialog;
import com.vaadin.flow.component.formlayout.FormLayout;
import com.vaadin.flow.component.grid.Grid;
import com.vaadin.flow.component.html.Div;
import com.vaadin.flow.component.html.Paragraph;
import com.vaadin.flow.component.html.Span;
import com.vaadin.flow.component.orderedlayout.FlexComponent;
import com.vaadin.flow.component.orderedlayout.HorizontalLayout;
import com.vaadin.flow.component.select.Select;
import com.vaadin.flow.component.tabs.Tab;
import com.vaadin.flow.component.tabs.Tabs;
import com.vaadin.flow.component.textfield.TextArea;
import com.vaadin.flow.component.textfield.TextField;
import com.vaadin.flow.data.binder.Binder;
import com.vaadin.flow.data.binder.BeanValidationBinder;
import com.vaadin.flow.data.binder.ValidationException;
import com.vaadin.flow.router.BeforeEvent;
import com.vaadin.flow.router.HasUrlParameter;
import com.vaadin.flow.router.PageTitle;
import com.vaadin.flow.router.Route;
import com.vaadin.flow.spring.security.AuthenticationContext;
import jakarta.annotation.security.RolesAllowed;

import java.util.Arrays;
import java.util.List;
import java.util.Optional;
import java.util.Set;
import java.util.UUID;
import java.util.stream.Collectors;

/**
 * Ficha de gestión de una inscripción conforme a las bases del concurso (categoría de adultos): comprobación
 * de requisitos, entidad que presenta, figuras y autoría, componentes con DNI, documentación y premio.
 * La vista solo recoge datos y muestra los errores; todas las reglas las aplican la entidad y los servicios.
 */
@Route("gestion/inscripcion")
@PageTitle("Inscripción | Gestión del concurso")
@RolesAllowed({"MUNICIPAL", "AGRUPACION"})
public class InscripcionDetalleView extends PaginaGestion implements HasUrlParameter<String> {

    private final InscripcionService inscripciones;
    private final ComponenteService componentes;
    private final PersonaService personas;
    private final AgrupacionService agrupaciones;
    private final AuthenticationContext authentication;
    private final boolean administrador;
    private UUID id;
    private int pestana = 0;
    private final Div contenido = new Div();

    public InscripcionDetalleView(InscripcionService inscripciones, ComponenteService componentes,
                                  PersonaService personas, AgrupacionService agrupaciones,
                                  AuthenticationContext authentication) {
        super("Inscripción", null);
        this.inscripciones = inscripciones;
        this.componentes = componentes;
        this.personas = personas;
        this.agrupaciones = agrupaciones;
        this.authentication = authentication;
        this.administrador = authentication.hasRole("MUNICIPAL");
    }

    @Override
    public void setParameter(BeforeEvent evento, String parametro) {
        try {
            this.id = UUID.fromString(parametro);
            InscripcionDetalle detalle = inscripciones.detalle(id);
            if (!administrador && !esPropia(detalle)) {
                Avisos.error("No tienes acceso a esa inscripción");
                evento.forwardTo(InscripcionesView.class);
                return;
            }
            construir();
        } catch (IllegalArgumentException | BusinessException e) {
            Avisos.error("La inscripción solicitada no existe");
            evento.forwardTo(InscripcionesView.class);
        }
    }

    private boolean esPropia(InscripcionDetalle detalle) {
        Optional<AgrupacionResumen> propia = authentication.getPrincipalName().flatMap(agrupaciones::deResponsable);
        return propia.isPresent() && propia.get().id().equals(detalle.resumen().agrupacionId());
    }

    /** Reconstruye la pantalla con los datos actuales, conservando la pestaña abierta. */
    private void construir() {
        removeAll();
        InscripcionDetalle d = inscripciones.detalle(id);
        InscripcionResumen r = d.resumen();

        Button volver = new Button("Volver a inscripciones", Iconos.de("arrow-left"),
                e -> UI.getCurrent().navigate(InscripcionesView.class));
        volver.addThemeVariants(ButtonVariant.TERTIARY);
        Span titulo = new Span(r.nombre() + " (" + Etiquetas.modalidad(r.modalidad()) + ", edición " + r.anio() + ")");
        titulo.getStyle().set("font-size", "1.5rem").set("font-weight", "800").set("color", "var(--c-marino)");
        Div cabecera = new Div(titulo, estado(r.estado()));
        cabecera.getStyle().set("display", "flex").set("gap", "14px").set("align-items", "center")
                .set("flex-wrap", "wrap").set("margin", "8px 0 14px");
        add(volver, cabecera);

        if (d.motivoSubsanacion() != null) {
            Div aviso = new Div(new Span("Subsanación pendiente: " + d.motivoSubsanacion()));
            aviso.addClassName("aviso-caja");
            add(aviso);
        }
        add(acciones(d));

        Tabs tabs = new Tabs(new Tab("Comprobación"), new Tab("Entidad"), new Tab("Figuras y autoría"),
                new Tab("Componentes"), new Tab("Documentación"), new Tab("Premio"));
        tabs.setSelectedIndex(pestana);
        tabs.addSelectedChangeListener(e -> {
            pestana = tabs.getSelectedIndex();
            mostrarPestana(inscripciones.detalle(id));
        });
        add(tabs, contenido);
        mostrarPestana(d);
    }

    private void mostrarPestana(InscripcionDetalle d) {
        contenido.removeAll();
        contenido.add(switch (pestana) {
            case 0 -> comprobacion(d);
            case 1 -> entidad(d);
            case 2 -> figuras(d);
            case 3 -> componentes(d);
            case 4 -> documentacion(d);
            default -> premio(d);
        });
    }

    // ------------------------------------------------------------------ acciones generales

    private Component acciones(InscripcionDetalle d) {
        EstadoInscripcion estado = d.resumen().estado();
        Button presentar = new Button("Presentar inscripción", Iconos.de("clipboard-check"), e -> presentar());
        presentar.addThemeVariants(ButtonVariant.PRIMARY);
        presentar.setEnabled(d.editable());
        Button pagar = new Button("Cobrar fianza (simulado)", Iconos.de("landmark"), e -> ejecutar(
                () -> inscripciones.pagarFianza(id), "Fianza cobrada: resguardo registrado"));
        pagar.setEnabled(estado != EstadoInscripcion.BAJA_COMUNICADA && !d.documentacion().resguardoFianza());
        Button baja = new Button("Comunicar baja", Iconos.de("trash-2"), e -> confirmarBaja());
        baja.addThemeVariants(ButtonVariant.ERROR);
        baja.setEnabled(estado != EstadoInscripcion.BAJA_COMUNICADA);
        HorizontalLayout barra = new HorizontalLayout(presentar, pagar, baja);
        if (administrador) {
            Button subsanar = new Button("Pedir subsanación", Iconos.de("triangle-alert"), e -> pedirSubsanacion());
            subsanar.setEnabled(estado == EstadoInscripcion.INSCRITA);
            barra.add(subsanar);
        }
        barra.getStyle().set("margin-bottom", "14px");
        return barra;
    }

    private void presentar() {
        try {
            inscripciones.presentar(id);
            Avisos.exito("Inscripción presentada: cumple las bases");
        } catch (InscripcionException e) {
            Avisos.error(e.getProblemas().isEmpty() ? e.getMessage()
                    : "La inscripción no cumple las bases. Revisa la pestaña Comprobación.");
            pestana = 0;
        } catch (BusinessException e) {
            Avisos.error(e.getMessage());
        }
        construir();
    }

    private void confirmarBaja() {
        ConfirmDialog dialogo = new ConfirmDialog();
        dialogo.setHeader("Comunicar la baja");
        dialogo.setText("La agrupación dejará de participar en la edición. Es un estado final. ¿Continuar?");
        dialogo.setCancelable(true);
        dialogo.setConfirmText("Comunicar baja");
        dialogo.addConfirmListener(e -> ejecutar(() -> inscripciones.comunicarBaja(id), "Baja comunicada"));
        dialogo.open();
    }

    private void pedirSubsanacion() {
        Dialog dialogo = new Dialog();
        dialogo.setHeaderTitle("Pedir subsanación");
        TextArea motivo = new TextArea("Qué hay que corregir");
        motivo.setWidthFull();
        Button enviar = new Button("Pedir subsanación", e -> {
            try {
                inscripciones.solicitarSubsanacion(id, motivo.getValue());
                dialogo.close();
                Avisos.exito("Subsanación solicitada");
                construir();
            } catch (BusinessException ex) {
                Avisos.error(ex.getMessage());
            }
        });
        enviar.addThemeVariants(ButtonVariant.PRIMARY);
        dialogo.add(motivo);
        dialogo.getFooter().add(new Button("Cancelar", e -> dialogo.close()), enviar);
        dialogo.setWidth("480px");
        dialogo.open();
    }

    /** Ejecuta una operación del servicio y refresca la pantalla; los errores de negocio se muestran como aviso. */
    private void ejecutar(Runnable operacion, String exito) {
        try {
            operacion.run();
            Avisos.exito(exito);
        } catch (BusinessException e) {
            Avisos.error(e.getMessage());
        }
        construir();
    }

    // ------------------------------------------------------------------ pestañas

    private Component comprobacion(InscripcionDetalle d) {
        var reglas = d.reglas();
        Div resumen = new Div(new Paragraph("Condiciones de la modalidad según las bases: fianza "
                + Etiquetas.euros(reglas.fianza()) + "; entre " + reglas.minComponentes() + " y " + reglas.maxComponentes()
                + " componentes; máximo de " + reglas.maxTeatro() + " personas con acceso al teatro"
                + (reglas.minCuerdasVoz() > 0 ? "; al menos " + reglas.minCuerdasVoz() + " cuerdas de voz" : "")
                + (reglas.instrumentosObligatorios().isEmpty() ? "" : "; instrumentación obligatoria: bombo con platillos y caja")
                + "."));
        Div lista = new Div();
        if (d.problemas().isEmpty()) {
            Div ok = new Div(Iconos.de("check"), new Span("La inscripción cumple todos los requisitos de las bases."));
            ok.addClassName("aviso-info");
            lista.add(ok);
        } else {
            var ul = new com.vaadin.flow.component.html.UnorderedList();
            ul.addClassName("comprobacion");
            d.problemas().forEach(p -> {
                var li = new com.vaadin.flow.component.html.ListItem(Iconos.de("triangle-alert"), new Span(p));
                li.addClassName("mal");
                ul.add(li);
            });
            lista.add(ul);
        }
        return tarjeta("Cumplimiento de las bases", resumen, lista);
    }

    private Component entidad(InscripcionDetalle d) {
        EntidadForm form = new EntidadForm();
        form.setNombre(d.entidad().nombre());
        form.setNif(d.entidad().nif());
        form.setEstatutosPresentados(d.entidad().estatutosPresentados());
        form.setCertificadoDigital(d.entidad().certificadoDigital());

        TextField nombre = new TextField("Nombre de la entidad");
        TextField nif = new TextField("CIF o DNI de la entidad");
        Checkbox estatutos = new Checkbox("Estatutos presentados");
        Checkbox certificado = new Checkbox("Dispone de certificado digital");
        Binder<EntidadForm> binder = new Binder<>(EntidadForm.class);
        binder.forField(nombre).bind(EntidadForm::getNombre, EntidadForm::setNombre);
        binder.forField(nif).withValidator(v -> v == null || v.isBlank() || Nif.esValido(v), "CIF o DNI no válido")
                .bind(EntidadForm::getNif, EntidadForm::setNif);
        binder.forField(estatutos).bind(EntidadForm::isEstatutosPresentados, EntidadForm::setEstatutosPresentados);
        binder.forField(certificado).bind(EntidadForm::isCertificadoDigital, EntidadForm::setCertificadoDigital);
        binder.readBean(form);
        Button guardar = guardar(() -> {
            EntidadForm nuevo = new EntidadForm();
            binder.writeBean(nuevo);
            inscripciones.actualizarEntidad(id, nuevo);
        }, d.editable());
        binder.setReadOnly(!d.editable());
        return tarjeta("Entidad que presenta la agrupación", new FormLayout(nombre, nif, estatutos, certificado), guardar);
    }

    private Component figuras(InscripcionDetalle d) {
        List<PersonaResumen> todas = personas.listar();
        ComboBox<PersonaResumen> representante = combo("Representante legal", todas, d.representanteLegal());
        ComboBox<PersonaResumen> portavoz = combo("Portavoz de la agrupación", todas, d.portavoz());
        ComboBox<PersonaResumen> musical = combo("Dirección musical", todas, d.direccionMusical());
        ComboBox<PersonaResumen> escenica = combo("Dirección escénica", todas, d.direccionEscenica());
        MultiSelectComboBox<PersonaResumen> letra = multiple("Autoría de la letra", todas, d.autoresLetra());
        MultiSelectComboBox<PersonaResumen> musica = multiple("Autoría de la música", todas, d.autoresMusica());
        List<Component> campos = List.of(representante, portavoz, musical, escenica, letra, musica);
        campos.forEach(c -> ((com.vaadin.flow.component.HasEnabled) c).setEnabled(d.editable()));

        Button guardar = guardar(() -> {
            FigurasForm form = new FigurasForm();
            form.setRepresentanteLegalId(id(representante.getValue()));
            form.setPortavozId(id(portavoz.getValue()));
            form.setDireccionMusicalId(id(musical.getValue()));
            form.setDireccionEscenicaId(id(escenica.getValue()));
            form.setAutoresLetraIds(ids(letra.getValue()));
            form.setAutoresMusicaIds(ids(musica.getValue()));
            inscripciones.actualizarFiguras(id, form);
        }, d.editable());
        Button nueva = new Button("Dar de alta una persona", Iconos.de("plus"), e -> altaPersona());
        nueva.setEnabled(d.editable());
        FormLayout formulario = new FormLayout();
        campos.forEach(c -> formulario.add(c));
        return tarjeta("Figuras obligatorias y autoría", formulario, new HorizontalLayout(guardar, nueva));
    }

    private void altaPersona() {
        Dialog dialogo = new Dialog();
        dialogo.setHeaderTitle("Nueva persona");
        TextField nombre = new TextField("Nombre");
        TextField apellidos = new TextField("Apellidos");
        TextField dni = new TextField("DNI o NIE (opcional)");
        BeanValidationBinder<PersonaForm> binder = new BeanValidationBinder<>(PersonaForm.class);
        binder.forField(nombre).bind("nombre");
        binder.forField(apellidos).bind("apellidos");
        binder.forField(dni).withValidator(v -> v == null || v.isBlank() || Nif.esValido(v), "DNI o NIE no válido")
                .bind("dni");
        Button crear = new Button("Crear", e -> {
            PersonaForm form = new PersonaForm();
            try {
                binder.writeBean(form);
                personas.crear(form);
                dialogo.close();
                Avisos.exito("Persona creada");
                construir();
            } catch (ValidationException ex) {
                Avisos.error("Revisa los campos marcados");
            } catch (BusinessException ex) {
                Avisos.error(ex.getMessage());
            }
        });
        crear.addThemeVariants(ButtonVariant.PRIMARY);
        dialogo.add(new FormLayout(nombre, apellidos, dni));
        dialogo.getFooter().add(new Button("Cancelar", e -> dialogo.close()), crear);
        dialogo.open();
    }

    private Component componentes(InscripcionDetalle d) {
        var reglas = d.reglas();
        long interpretes = d.componentes().stream().filter(c -> c.rol() == RolComponente.INTERPRETE).count();
        Div recuento = new Div(new Span(interpretes + " componentes (mínimo " + reglas.minComponentes() + ", máximo "
                + reglas.maxComponentes() + "). Personas con acceso al teatro: " + d.componentes().size()
                + " de " + reglas.maxTeatro() + "."));
        recuento.addClassName("aviso-info");

        Grid<ComponenteResumen> grid = new Grid<>();
        grid.addColumn(ComponenteResumen::nombreCompleto).setHeader("Nombre");
        grid.addColumn(c -> Etiquetas.rolComponente(c.rol())).setHeader("Papel");
        grid.addColumn(c -> Etiquetas.cuerda(c.cuerdaVoz())).setHeader("Cuerda de voz");
        grid.addColumn(c -> Etiquetas.instrumento(c.instrumento())).setHeader("Instrumento");
        grid.addComponentColumn(c -> {
            Button quitar = new Button("Quitar", e -> ejecutar(() -> componentes.quitar(id, c.id()), "Componente quitado"));
            quitar.setEnabled(d.editable());
            return quitar;
        }).setHeader("");
        grid.setItems(d.componentes());
        grid.setAllRowsVisible(true);

        TextField nombre = new TextField("Nombre");
        TextField apellidos = new TextField("Apellidos");
        TextField dni = new TextField("DNI o NIE");
        Select<RolComponente> rol = new Select<>();
        rol.setLabel("Papel");
        rol.setItems(Arrays.asList(RolComponente.values()));
        rol.setItemLabelGenerator(Etiquetas::rolComponente);
        Select<CuerdaVoz> cuerda = new Select<>();
        cuerda.setLabel("Cuerda de voz");
        cuerda.setEmptySelectionAllowed(true);
        cuerda.setItems(Arrays.asList(CuerdaVoz.values()));
        cuerda.setItemLabelGenerator(Etiquetas::cuerda);
        Select<Instrumento> instrumento = new Select<>();
        instrumento.setLabel("Instrumento");
        instrumento.setEmptySelectionAllowed(true);
        instrumento.setItems(Arrays.asList(Instrumento.values()));
        instrumento.setItemLabelGenerator(Etiquetas::instrumento);
        rol.addValueChangeListener(e -> cuerda.setEnabled(e.getValue() == RolComponente.INTERPRETE));

        BeanValidationBinder<ComponenteForm> binder = new BeanValidationBinder<>(ComponenteForm.class);
        binder.forField(nombre).bind("nombre");
        binder.forField(apellidos).bind("apellidos");
        binder.forField(dni).asRequired("Indica el DNI o NIE")
                .withValidator(Nif::esValido, "DNI o NIE no válido").bind("dni");
        binder.forField(rol).bind("rol");
        binder.forField(cuerda).bind("cuerdaVoz");
        binder.forField(instrumento).bind("instrumento");
        binder.readBean(new ComponenteForm());

        Button anadir = new Button("Añadir componente", Iconos.de("plus"), e -> {
            ComponenteForm form = new ComponenteForm();
            try {
                binder.writeBean(form);
                componentes.anadir(id, form);
                Avisos.exito("Componente añadido");
                construir();
            } catch (ValidationException ex) {
                Avisos.error("Revisa los campos marcados: el DNI o NIE debe ser válido");
            } catch (BusinessException ex) {
                Avisos.error(ex.getMessage());
            }
        });
        anadir.addThemeVariants(ButtonVariant.PRIMARY);
        anadir.setEnabled(d.editable());
        return tarjeta("Componentes", recuento, grid,
                tarjeta("Añadir componente", new FormLayout(nombre, apellidos, dni, rol, cuerda, instrumento), anadir));
    }

    private Component documentacion(InscripcionDetalle d) {
        DocumentacionForm form = new DocumentacionForm();
        form.setHojaInscripcionFirmada(d.documentacion().hojaInscripcionFirmada());
        form.setBoletinInscripcion(d.documentacion().boletinInscripcion());
        form.setResguardoFianza(d.documentacion().resguardoFianza());
        Checkbox hoja = new Checkbox("Hoja de inscripción firmada");
        Checkbox boletin = new Checkbox("Boletín de inscripción");
        Checkbox resguardo = new Checkbox("Resguardo de la fianza (" + Etiquetas.euros(d.resumen().fianza()) + ")");
        Binder<DocumentacionForm> binder = new Binder<>(DocumentacionForm.class);
        binder.forField(hoja).bind(DocumentacionForm::isHojaInscripcionFirmada, DocumentacionForm::setHojaInscripcionFirmada);
        binder.forField(boletin).bind(DocumentacionForm::isBoletinInscripcion, DocumentacionForm::setBoletinInscripcion);
        binder.forField(resguardo).bind(DocumentacionForm::isResguardoFianza, DocumentacionForm::setResguardoFianza);
        binder.readBean(form);
        binder.setReadOnly(!d.editable());
        Button guardar = guardar(() -> {
            DocumentacionForm nuevo = new DocumentacionForm();
            binder.writeBean(nuevo);
            inscripciones.actualizarDocumentacion(id, nuevo);
        }, d.editable());

        DatePicker entrega = new DatePicker("Fecha de entrega del proyecto de escenografía");
        entrega.setValue(d.documentacion().proyectoEscenografiaEntregado());
        Button registrar = new Button("Registrar entrega", e -> {
            if (entrega.getValue() == null) {
                Avisos.error("Indica la fecha de entrega");
                return;
            }
            ejecutar(() -> inscripciones.registrarProyecto(id, entrega.getValue()), "Entrega del proyecto registrada");
        });
        registrar.setEnabled(d.resumen().estado() != EstadoInscripcion.BAJA_COMUNICADA);
        String plazo = d.limiteProyecto() == null
                ? "Todavía no hay una actuación programada: el proyecto debe entregarse al menos 30 días naturales antes de la primera actuación."
                : "Primera actuación: " + Etiquetas.fecha(d.primeraActuacion()) + ". Último día para entregar el proyecto: "
                        + Etiquetas.fecha(d.limiteProyecto()) + " (30 días naturales antes).";
        Div aviso = new Div(new Span(plazo));
        aviso.addClassName("aviso-info");
        return tarjeta("Documentación obligatoria", new Div(hoja, boletin, resguardo), guardar,
                tarjeta("Proyecto de escenografía", aviso, new HorizontalLayout(entrega, registrar)));
    }

    private Component premio(InscripcionDetalle d) {
        if (!administrador) {
            return tarjeta("Premio", new Span(d.resumen().tienePremio()
                    ? "Premio concedido: " + d.resumen().detallePremio() : "Sin premio concedido."));
        }
        Checkbox tiene = new Checkbox("Tiene premio en esta edición");
        tiene.setValue(d.resumen().tienePremio());
        TextField detalle = new TextField("Premio (por ejemplo, 1er Premio, 2º Premio o Aguja de Oro)");
        detalle.setWidthFull();
        detalle.setValue(d.resumen().detallePremio() == null ? "" : d.resumen().detallePremio());
        detalle.setEnabled(tiene.getValue());
        tiene.addValueChangeListener(e -> detalle.setEnabled(e.getValue()));
        Button guardar = new Button("Guardar premio", e -> {
            if (tiene.getValue()) {
                ejecutar(() -> inscripciones.otorgarPremio(id, detalle.getValue()), "Premio registrado");
            } else {
                ejecutar(() -> inscripciones.retirarPremio(id), "Premio retirado");
            }
        });
        guardar.addThemeVariants(ButtonVariant.PRIMARY);
        Div ayuda = new Div(new Span("Los premios se registran antes de cerrar la edición: una edición cerrada ya no admite cambios."));
        ayuda.addClassName("aviso-info");
        return tarjeta("Premio de la agrupación", ayuda, tiene, detalle, guardar);
    }

    // ------------------------------------------------------------------ utilidades

    /** Botón «Guardar» que ejecuta la operación y muestra el resultado o el error de validación. */
    private Button guardar(GuardarAccion accion, boolean habilitado) {
        Button boton = new Button("Guardar", e -> {
            try {
                accion.ejecutar();
                Avisos.exito("Datos guardados");
                construir();
            } catch (ValidationException ex) {
                Avisos.error("Revisa los campos marcados");
            } catch (BusinessException | IllegalArgumentException ex) {
                Avisos.error(ex.getMessage());
            }
        });
        boton.addThemeVariants(ButtonVariant.PRIMARY);
        boton.setEnabled(habilitado);
        return boton;
    }

    @FunctionalInterface
    private interface GuardarAccion {
        void ejecutar() throws ValidationException;
    }

    private static ComboBox<PersonaResumen> combo(String etiqueta, List<PersonaResumen> personas, PersonaResumen valor) {
        ComboBox<PersonaResumen> combo = new ComboBox<>(etiqueta);
        combo.setItems(personas);
        combo.setItemLabelGenerator(PersonaResumen::nombreCompleto);
        combo.setValue(valor == null ? null : personas.stream().filter(p -> p.id().equals(valor.id())).findFirst().orElse(null));
        combo.setClearButtonVisible(true);
        return combo;
    }

    private static MultiSelectComboBox<PersonaResumen> multiple(String etiqueta, List<PersonaResumen> personas,
                                                                Set<PersonaResumen> valor) {
        MultiSelectComboBox<PersonaResumen> combo = new MultiSelectComboBox<>(etiqueta);
        combo.setItems(personas);
        combo.setItemLabelGenerator(PersonaResumen::nombreCompleto);
        Set<UUID> elegidos = valor.stream().map(PersonaResumen::id).collect(Collectors.toSet());
        combo.setValue(personas.stream().filter(p -> elegidos.contains(p.id())).collect(Collectors.toSet()));
        return combo;
    }

    private static UUID id(PersonaResumen persona) {
        return persona == null ? null : persona.id();
    }

    private static Set<UUID> ids(Set<PersonaResumen> personas) {
        return personas.stream().map(PersonaResumen::id).collect(Collectors.toSet());
    }
}
