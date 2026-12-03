package com.iwcarnaval.agrupacion;

import com.iwcarnaval.TestDatos;
import com.iwcarnaval.edicion.Edicion;
import com.iwcarnaval.edicion.EdicionCerradaException;
import com.iwcarnaval.edicion.PlazoCerradoException;
import com.iwcarnaval.edicion.ReglasModalidad;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.time.LocalDate;

import static com.iwcarnaval.TestDatos.BASES;
import static com.iwcarnaval.TestDatos.HOY;
import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

/** Reglas de {@link Inscripcion}, {@link Componente} y de las bases del concurso (sin Spring). */
class InscripcionTest {

    private final Edicion edicion = TestDatos.edicion();
    private final Agrupacion chirigota = TestDatos.agrupacion("Los Mareantes", Modalidad.CHIRIGOTA);

    private Inscripcion borrador() {
        return new Inscripcion(edicion, chirigota, BASES.fianza(Modalidad.CHIRIGOTA), HOY);
    }

    @Test
    void naceEnBorradorYConservaElNombre() {
        Inscripcion inscripcion = borrador();
        assertThat(inscripcion.getEstado()).isEqualTo(EstadoInscripcion.BORRADOR);
        assertThat(inscripcion.getFianza()).isEqualByComparingTo("300.00");

        chirigota.setNombre("Los Nuevos Mareantes");
        assertThat(inscripcion.getNombreEnEdicion()).isEqualTo("Los Mareantes");   // dato congelado
    }

    @Test
    void noSeInscribeFueraDePlazoNiEnEdicionCerrada() {
        assertThatThrownBy(() -> new Inscripcion(edicion, chirigota, BigDecimal.TEN, LocalDate.of(2027, 2, 1)))
                .isInstanceOf(PlazoCerradoException.class);
        edicion.cerrar();
        assertThatThrownBy(this::borrador).isInstanceOf(EdicionCerradaException.class);
    }

    @Test
    void presentarUnaInscripcionCompletaLaDejaInscrita() {
        Inscripcion inscripcion = TestDatos.completa(edicion, chirigota);
        assertThat(inscripcion.getEstado()).isEqualTo(EstadoInscripcion.INSCRITA);
        assertThat(inscripcion.problemas(BASES.reglas(Modalidad.CHIRIGOTA))).isEmpty();
    }

    @Test
    void presentarUnaInscripcionVaciaDevuelveTodosLosIncumplimientos() {
        Inscripcion inscripcion = borrador();
        assertThatThrownBy(() -> inscripcion.presentar(BASES.reglas(Modalidad.CHIRIGOTA)))
                .isInstanceOfSatisfying(InscripcionException.class, e -> assertThat(e.getProblemas())
                        .anyMatch(p -> p.contains("entidad"))
                        .anyMatch(p -> p.contains("representante legal"))
                        .anyMatch(p -> p.contains("portavoz"))
                        .anyMatch(p -> p.contains("dirección musical"))
                        .anyMatch(p -> p.contains("autoría de la letra"))
                        .anyMatch(p -> p.contains("hoja de inscripción"))
                        .anyMatch(p -> p.contains("resguardo"))
                        .anyMatch(p -> p.contains("mínimo es 7"))
                        .anyMatch(p -> p.contains("bombo con platillos")));
        assertThat(inscripcion.getEstado()).isEqualTo(EstadoInscripcion.BORRADOR);
    }

    @Test
    void elMaximoDeComponentesSeControlaAlAnadir() {
        Inscripcion inscripcion = borrador();
        ReglasModalidad reglas = BASES.reglas(Modalidad.CHIRIGOTA);
        for (int i = 0; i < reglas.maxComponentes(); i++) {
            inscripcion.asegurarCupo(RolComponente.INTERPRETE, reglas);
            new Componente(TestDatos.persona(), inscripcion, RolComponente.INTERPRETE, null, null);
        }
        assertThatThrownBy(() -> inscripcion.asegurarCupo(RolComponente.INTERPRETE, reglas))
                .isInstanceOf(InscripcionException.class).hasMessageContaining("máximo 12");
    }

    @Test
    void elTotalDelTeatroIncluyeApoyoYRondalla() {
        Agrupacion coro = TestDatos.agrupacion("Coro", Modalidad.CORO);
        Inscripcion inscripcion = new Inscripcion(edicion, coro, BASES.fianza(Modalidad.CORO), HOY);
        ReglasModalidad reglas = BASES.reglas(Modalidad.CORO);
        for (int i = 0; i < reglas.maxTeatro(); i++) {
            RolComponente rol = i < 35 ? RolComponente.INTERPRETE : RolComponente.APOYO;
            inscripcion.asegurarCupo(rol, reglas);
            new Componente(TestDatos.persona(), inscripcion, rol, null, null);
        }
        assertThatThrownBy(() -> inscripcion.asegurarCupo(RolComponente.APOYO, reglas))
                .isInstanceOf(InscripcionException.class).hasMessageContaining("63");
    }

    @Test
    void elCoroNecesitaTresCuerdasDeVozYLaComparsaDos() {
        Agrupacion coro = TestDatos.agrupacion("Coro", Modalidad.CORO);
        Inscripcion inscripcion = TestDatos.completaSinPresentar(edicion, coro, p -> p);
        // Se dejan todos los intérpretes en una sola cuerda
        Inscripcion unaCuerda = new Inscripcion(TestDatos.edicion(), coro, BASES.fianza(Modalidad.CORO), HOY);
        for (int i = 0; i < 18; i++) {
            new Componente(TestDatos.persona(), unaCuerda, RolComponente.INTERPRETE, CuerdaVoz.PRIMERA, null);
        }
        assertThat(unaCuerda.problemas(BASES.reglas(Modalidad.CORO))).anyMatch(p -> p.contains("3 cuerdas de voz"));
        assertThat(inscripcion.problemas(BASES.reglas(Modalidad.CORO))).noneMatch(p -> p.contains("cuerdas"));
    }

    @Test
    void todoComponenteNecesitaDni() {
        Inscripcion inscripcion = borrador();
        Persona sinDni = new Persona("Ana", "Pérez");
        assertThatThrownBy(() -> new Componente(sinDni, inscripcion, RolComponente.INTERPRETE, null, null))
                .isInstanceOf(InscripcionException.class).hasMessageContaining("DNI");
    }

    @Test
    void unaPersonaNoPuedeSerComponenteDosVeces() {
        Inscripcion inscripcion = borrador();
        Persona ana = TestDatos.persona();
        new Componente(ana, inscripcion, RolComponente.INTERPRETE, null, null);
        assertThatThrownBy(() -> new Componente(ana, inscripcion, RolComponente.APOYO, null, null))
                .isInstanceOf(InscripcionException.class);
    }

    @Test
    void laListaDeComponentesEsUnaCopia() {
        assertThatThrownBy(() -> borrador().getComponentes().add(null)).isInstanceOf(UnsupportedOperationException.class);
    }

    @Test
    void presentadaNoSeEditaHastaPedirSubsanacion() {
        Inscripcion inscripcion = TestDatos.completa(edicion, chirigota);
        assertThatThrownBy(() -> inscripcion.setPortavoz(TestDatos.persona())).isInstanceOf(InscripcionException.class);

        inscripcion.solicitarSubsanacion("Corregir el boletín");
        assertThat(inscripcion.getEstado()).isEqualTo(EstadoInscripcion.SUBSANACION_PENDIENTE);
        assertThat(inscripcion.getMotivoSubsanacion()).isEqualTo("Corregir el boletín");
        inscripcion.setPortavoz(TestDatos.persona());                      // ahora sí
        inscripcion.presentar(BASES.reglas(Modalidad.CHIRIGOTA));
        assertThat(inscripcion.getEstado()).isEqualTo(EstadoInscripcion.INSCRITA);
        assertThat(inscripcion.getMotivoSubsanacion()).isNull();
    }

    @Test
    void laSubsanacionExigeMotivoYEstarInscrita() {
        assertThatThrownBy(() -> borrador().solicitarSubsanacion("x")).isInstanceOf(InscripcionException.class);
        Inscripcion inscrita = TestDatos.completa(edicion, chirigota);
        assertThatThrownBy(() -> inscrita.solicitarSubsanacion(" ")).isInstanceOf(InscripcionException.class);
    }

    @Test
    void laBajaEsEstadoFinal() {
        Inscripcion inscripcion = borrador();
        inscripcion.comunicarBaja();
        assertThat(inscripcion.isActiva()).isFalse();
        assertThatThrownBy(inscripcion::comunicarBaja).isInstanceOf(InscripcionException.class);
    }

    @Test
    void elProyectoDeEscenografiaSeEntregaConTreintaDiasDeAntelacion() {
        Inscripcion inscripcion = borrador();
        LocalDate actuacion = HOY.plusDays(40);
        assertThat(Inscripcion.fechaLimiteProyecto(actuacion)).isEqualTo(HOY.plusDays(10));

        inscripcion.registrarProyecto(HOY.plusDays(10), actuacion);          // el último día vale
        assertThatThrownBy(() -> inscripcion.registrarProyecto(HOY.plusDays(11), actuacion))
                .isInstanceOf(InscripcionException.class).hasMessageContaining("30 días");
        assertThatThrownBy(() -> inscripcion.comprobarProyectoAntesDe(HOY.plusDays(39)))
                .isInstanceOf(InscripcionException.class);
        inscripcion.comprobarProyectoAntesDe(HOY.plusDays(41));
    }

    @Test
    void elPremioNecesitaDetalleYSePuedeRetirar() {
        Inscripcion inscripcion = TestDatos.completa(edicion, chirigota);
        assertThatThrownBy(() -> inscripcion.otorgarPremio(" ")).isInstanceOf(InscripcionException.class);
        inscripcion.otorgarPremio("1er Premio");
        assertThat(inscripcion.isTienePremio()).isTrue();
        assertThat(inscripcion.getDetallePremio()).isEqualTo("1er Premio");
        inscripcion.retirarPremio();
        assertThat(inscripcion.isTienePremio()).isFalse();
        assertThat(inscripcion.getDetallePremio()).isNull();
    }

    @Test
    void conLaEdicionCerradaNoSePremia() {
        Inscripcion inscripcion = TestDatos.completa(edicion, chirigota);
        edicion.cerrar();
        assertThatThrownBy(() -> inscripcion.otorgarPremio("1er Premio")).isInstanceOf(EdicionCerradaException.class);
    }

    @Test
    void entidadesSeComparanPorIdentificador() {
        Agrupacion a = TestDatos.agrupacion("A", Modalidad.CORO);
        Agrupacion b = TestDatos.agrupacion("A", Modalidad.CORO);
        assertThat(a).isNotEqualTo(b).isEqualTo(a);
    }
}
