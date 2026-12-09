package com.iwcarnaval.archivo;

import com.iwcarnaval.TestDatos;
import com.iwcarnaval.actuacion.ActuacionException;
import com.iwcarnaval.actuacion.ActuacionResumen;
import com.iwcarnaval.actuacion.PiezaForm;
import com.iwcarnaval.actuacion.PiezaResumen;
import com.iwcarnaval.actuacion.PuntuacionService;
import com.iwcarnaval.actuacion.RepertorioService;
import com.iwcarnaval.actuacion.SorteoService;
import com.iwcarnaval.actuacion.TipoPieza;
import com.iwcarnaval.agrupacion.AgrupacionForm;
import com.iwcarnaval.agrupacion.AgrupacionService;
import com.iwcarnaval.agrupacion.ComponenteForm;
import com.iwcarnaval.agrupacion.ComponenteService;
import com.iwcarnaval.agrupacion.CuerdaVoz;
import com.iwcarnaval.agrupacion.DocumentacionForm;
import com.iwcarnaval.agrupacion.EntidadForm;
import com.iwcarnaval.agrupacion.EstadoInscripcion;
import com.iwcarnaval.agrupacion.FigurasForm;
import com.iwcarnaval.agrupacion.InscripcionException;
import com.iwcarnaval.agrupacion.InscripcionResumen;
import com.iwcarnaval.agrupacion.InscripcionService;
import com.iwcarnaval.agrupacion.Instrumento;
import com.iwcarnaval.agrupacion.Modalidad;
import com.iwcarnaval.agrupacion.PersonaForm;
import com.iwcarnaval.agrupacion.PersonaResumen;
import com.iwcarnaval.agrupacion.PersonaService;
import com.iwcarnaval.agrupacion.RolComponente;
import com.iwcarnaval.common.BusinessException;
import com.iwcarnaval.common.Nif;
import com.iwcarnaval.common.Nota;
import com.iwcarnaval.edicion.EdicionForm;
import com.iwcarnaval.edicion.EdicionResumen;
import com.iwcarnaval.edicion.EdicionService;
import com.iwcarnaval.edicion.Fase;
import com.iwcarnaval.edicion.JornadaResumen;
import com.iwcarnaval.jurado.JuradoForm;
import com.iwcarnaval.jurado.JuradoResumen;
import com.iwcarnaval.jurado.JuradoService;
import com.iwcarnaval.usuario.Rol;
import com.iwcarnaval.usuario.UsuarioException;
import com.iwcarnaval.usuario.UsuarioService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.Clock;
import java.time.LocalDate;
import java.util.List;
import java.util.Set;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

/**
 * Prueba de integración: el caso de uso completo recorre servicios, entidades, repositorios y base de datos
 * reales (H2). Cada prueba se deshace al terminar ({@code @Transactional}).
 */
@SpringBootTest
@Transactional
class FlujoCompletoTest {

    @Autowired EdicionService ediciones;
    @Autowired AgrupacionService agrupaciones;
    @Autowired InscripcionService inscripciones;
    @Autowired ComponenteService componentes;
    @Autowired PersonaService personas;
    @Autowired SorteoService sorteo;
    @Autowired JuradoService juradoService;
    @Autowired PuntuacionService puntuaciones;
    @Autowired RepertorioService repertorio;
    @Autowired ArchivoService archivo;
    @Autowired UsuarioService usuarios;
    @Autowired Clock clock;

    private int dni = 0;

    private ComponenteForm componente(RolComponente rol, CuerdaVoz cuerda, Instrumento instrumento) {
        ComponenteForm f = new ComponenteForm();
        f.setNombre("Nombre" + dni);
        f.setApellidos("Apellido" + dni);
        f.setDni(TestDatos.dni(1000 + dni++));
        f.setRol(rol);
        f.setCuerdaVoz(cuerda);
        f.setInstrumento(instrumento);
        return f;
    }

    private PersonaResumen persona() {
        PersonaForm f = new PersonaForm();
        f.setNombre("Persona" + dni);
        f.setApellidos("Prueba");
        f.setDni(TestDatos.dni(1000 + dni++));
        return personas.crear(f);
    }

    private EdicionResumen convocar(LocalDate hoy) {
        EdicionForm form = new EdicionForm();
        form.setAnio(2099);
        form.setBases("Bases de prueba");
        form.setInicioInscripcion(hoy.minusDays(1));
        form.setFinInscripcion(hoy.plusDays(30));
        return ediciones.convocar(form);
    }

    /** Deja la inscripción completa (entidad, figuras, documentación y componentes) y la presenta. */
    private InscripcionResumen inscribirYPresentar(UUID agrupacionId, UUID edicionId) {
        InscripcionResumen i = inscripciones.inscribir(agrupacionId, edicionId);
        EntidadForm entidad = new EntidadForm();
        entidad.setNombre("Asociación de prueba");
        entidad.setNif("A58818501");
        entidad.setEstatutosPresentados(true);
        inscripciones.actualizarEntidad(i.id(), entidad);
        FigurasForm figuras = new FigurasForm();
        figuras.setRepresentanteLegalId(persona().id());
        figuras.setPortavozId(persona().id());
        figuras.setDireccionMusicalId(persona().id());
        figuras.setDireccionEscenicaId(persona().id());
        figuras.setAutoresLetraIds(Set.of(persona().id()));
        figuras.setAutoresMusicaIds(Set.of(persona().id()));
        inscripciones.actualizarFiguras(i.id(), figuras);
        DocumentacionForm doc = new DocumentacionForm();
        doc.setHojaInscripcionFirmada(true);
        doc.setBoletinInscripcion(true);
        inscripciones.actualizarDocumentacion(i.id(), doc);
        inscripciones.pagarFianza(i.id());          // el resguardo de la fianza queda registrado
        return i;
    }

    @Test
    void desdeLaConvocatoriaHastaLosResultadosYElPremio() {
        LocalDate hoy = LocalDate.now(clock);
        EdicionResumen edicion = convocar(hoy);
        UUID chirigota = agrupaciones.crear(agrupacion("Los Probadores", Modalidad.CHIRIGOTA)).id();
        UUID cuarteto = agrupaciones.crear(agrupacion("Cuarteto de Pruebas", Modalidad.CUARTETO)).id();

        InscripcionResumen i1 = inscribirYPresentar(chirigota, edicion.id());
        assertThat(i1.fianza()).isEqualByComparingTo("300.00");
        assertThat(inscribirYPresentar(cuarteto, edicion.id()).fianza()).isEqualByComparingTo("150.00");

        // Aún sin componentes: no se puede presentar y se informa de todo lo que falta
        assertThatThrownBy(() -> inscripciones.presentar(i1.id()))
                .isInstanceOfSatisfying(InscripcionException.class, e -> assertThat(e.getProblemas())
                        .anyMatch(p -> p.contains("mínimo es 7")).anyMatch(p -> p.contains("bombo con platillos")));

        componentes.anadir(i1.id(), componente(RolComponente.INTERPRETE, null, Instrumento.BOMBO_CON_PLATILLOS));
        componentes.anadir(i1.id(), componente(RolComponente.INTERPRETE, null, Instrumento.CAJA));
        for (int k = 0; k < 5; k++) {
            componentes.anadir(i1.id(), componente(RolComponente.INTERPRETE, null, null));
        }
        assertThat(inscripciones.presentar(i1.id()).estado()).isEqualTo(EstadoInscripcion.INSCRITA);
        assertThatThrownBy(() -> componentes.anadir(i1.id(), componente(RolComponente.INTERPRETE, null, null)))
                .isInstanceOf(InscripcionException.class);   // ya presentada: no se edita

        JornadaResumen jornada = ediciones.crearJornada(edicion.id(), hoy.plusDays(40), Fase.PRELIMINAR);
        var actuacion = sorteo.programar(jornada.id(), i1.id());
        assertThat(sorteo.sortear(jornada.id())).extracting(ActuacionResumen::orden).containsExactly(1);
        assertThat(sorteo.registrarTiempos(actuacion.id(), 10, 35).minutosMontaje()).isEqualTo(10);
        assertThatThrownBy(() -> sorteo.registrarTiempos(actuacion.id(), 10, 36)).isInstanceOf(ActuacionException.class);

        JuradoForm jf = new JuradoForm();
        jf.setNombre("Marta");
        jf.setApellidos("Ramos");
        jf.setUsername("jurado-test");
        jf.setPassword("contraseña-segura");
        JuradoResumen jurado = juradoService.alta(jf);

        // Con el repertorio incompleto no se puntúa
        assertThat(actuacion.repertorioCompleto()).isFalse();
        assertThatThrownBy(() -> puntuaciones.puntuar(actuacion.id(), jurado.id(), new BigDecimal("9.5"), null))
                .isInstanceOf(ActuacionException.class).hasMessageContaining("repertorio");

        for (TipoPieza tipo : List.of(TipoPieza.PRESENTACION, TipoPieza.PASODOBLE, TipoPieza.PASODOBLE,
                TipoPieza.CUPLE, TipoPieza.CUPLE, TipoPieza.POPURRI)) {
            repertorio.asignarAActuacion(actuacion.id(), pieza(tipo).id());
        }
        assertThatThrownBy(() -> repertorio.asignarAActuacion(actuacion.id(), pieza(TipoPieza.POPURRI).id()))
                .isInstanceOf(ActuacionException.class).hasMessageContaining("máximo");

        puntuaciones.puntuar(actuacion.id(), jurado.id(), new BigDecimal("9.5"), "Excelente");
        assertThatThrownBy(() -> puntuaciones.puntuar(actuacion.id(), jurado.id(), new BigDecimal("5"), null))
                .isInstanceOf(BusinessException.class);

        assertThat(archivo.resultados(edicion.id()).get(0).puntuacionTotal()).isEqualTo(Nota.de("9.5"));

        // El premio se registra antes de cerrar y aparece en el portal
        inscripciones.otorgarPremio(i1.id(), "1er Premio");
        assertThat(archivo.premiados().agrupaciones()).extracting(Premiados.PremioAgrupacion::detalle)
                .contains("1er Premio");
        assertThat(archivo.agrupaciones(null, 2099, true, null)).extracting(TarjetaAgrupacion::nombre)
                .containsExactly("Los Probadores");
        assertThat(archivo.agrupaciones(Modalidad.CUARTETO, null, true, null)).isEmpty();

        ediciones.cerrar(edicion.id());
        assertThatThrownBy(() -> ediciones.crearJornada(edicion.id(), hoy.plusDays(50), Fase.FINAL))
                .isInstanceOf(BusinessException.class).hasMessageContaining("cerrada");
        assertThatThrownBy(() -> inscripciones.retirarPremio(i1.id())).isInstanceOf(BusinessException.class);
    }

    @Test
    void elPortalSoloMuestraInscripcionesPresentadas() {
        LocalDate hoy = LocalDate.now(clock);
        EdicionResumen edicion = convocar(hoy);
        UUID borrador = agrupaciones.crear(agrupacion("Solo Borrador", Modalidad.CORO)).id();
        inscripciones.inscribir(borrador, edicion.id());
        assertThat(archivo.agrupaciones(null, 2099, false, null)).isEmpty();
        assertThat(archivo.contarPorModalidad(2099).values()).containsOnly(0L);
    }

    @Test
    void elDniDeLosComponentesSeValida() {
        LocalDate hoy = LocalDate.now(clock);
        EdicionResumen edicion = convocar(hoy);
        UUID id = agrupaciones.crear(agrupacion("Coro", Modalidad.CORO)).id();
        InscripcionResumen i = inscripciones.inscribir(id, edicion.id());
        ComponenteForm malo = componente(RolComponente.INTERPRETE, CuerdaVoz.PRIMERA, null);
        malo.setDni("12345678A");
        assertThatThrownBy(() -> componentes.anadir(i.id(), malo)).isInstanceOf(Nif.NifInvalidoException.class);
        ComponenteForm sinDni = componente(RolComponente.INTERPRETE, CuerdaVoz.PRIMERA, null);
        sinDni.setDni(" ");
        assertThatThrownBy(() -> componentes.anadir(i.id(), sinDni)).isInstanceOf(InscripcionException.class);
    }

    @Test
    void lasContrasenasSeGuardanCodificadasYSeExigeLongitudMinima() {
        assertThatThrownBy(() -> usuarios.crear("corto", "123", Rol.MUNICIPAL, null)).isInstanceOf(UsuarioException.class);
        var usuario = usuarios.crear("nuevo-usuario", "contraseña-larga", Rol.MUNICIPAL, "a@b.es");
        assertThat(usuario.getPasswordHash()).startsWith("$2").isNotEqualTo("contraseña-larga");
        assertThatThrownBy(() -> usuarios.crear("nuevo-usuario", "otra-contraseña", Rol.JURADO, null))
                .isInstanceOf(UsuarioException.class).hasMessageContaining("Ya existe");
    }

    @Test
    void ningunAdministradorSePuedeDesactivar() {
        var admin = usuarios.crear("admin-uno", "contraseña-larga", Rol.MUNICIPAL, null);
        var otro = usuarios.crear("admin-dos", "contraseña-larga", Rol.MUNICIPAL, null);
        var jurado = usuarios.crear("jurado-uno", "contraseña-larga", Rol.JURADO, null);
        assertThatThrownBy(() -> usuarios.desactivar(admin.getId(), "admin-uno")).isInstanceOf(UsuarioException.class);
        assertThatThrownBy(() -> usuarios.desactivar(otro.getId(), "admin-uno")).isInstanceOf(UsuarioException.class);
        usuarios.desactivar(jurado.getId(), "admin-uno");
        assertThat(jurado.isActivo()).isFalse();
    }

    private PiezaResumen pieza(TipoPieza tipo) {
        PiezaForm form = new PiezaForm();
        form.setTitulo("Pieza " + UUID.randomUUID());
        form.setTipo(tipo);
        return repertorio.crear(form);
    }

    private static AgrupacionForm agrupacion(String nombre, Modalidad modalidad) {
        AgrupacionForm form = new AgrupacionForm();
        form.setNombre(nombre);
        form.setModalidad(modalidad);
        return form;
    }
}
