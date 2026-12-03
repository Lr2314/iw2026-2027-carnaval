package com.iwcarnaval.actuacion;

import com.iwcarnaval.TestDatos;
import com.iwcarnaval.agrupacion.Agrupacion;
import com.iwcarnaval.agrupacion.Inscripcion;
import com.iwcarnaval.agrupacion.Modalidad;
import com.iwcarnaval.agrupacion.Persona;
import com.iwcarnaval.common.Nota;
import com.iwcarnaval.edicion.Edicion;
import com.iwcarnaval.edicion.EdicionCerradaException;
import com.iwcarnaval.edicion.Fase;
import com.iwcarnaval.edicion.Jornada;
import com.iwcarnaval.jurado.Jurado;
import com.iwcarnaval.usuario.Rol;
import com.iwcarnaval.usuario.Usuario;
import org.junit.jupiter.api.Test;

import java.time.LocalDate;
import java.util.List;

import static com.iwcarnaval.TestDatos.BASES;
import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

/** Reglas de {@link Actuacion}: inscripción presentada, tiempos, repertorio y puntuaciones (sin Spring). */
class ActuacionTest {

    private final Edicion edicion = TestDatos.edicion();
    private final Jornada jornada = new Jornada(edicion, LocalDate.of(2027, 2, 5), Fase.PRELIMINAR);
    private final Agrupacion chirigota = TestDatos.agrupacion("Los Mareantes", Modalidad.CHIRIGOTA);
    private final Inscripcion inscripcion = TestDatos.completa(edicion, chirigota);

    private static Jurado jurado(String nombre) {
        return new Jurado(new Persona(nombre, "Jurado"), new Usuario("u-" + nombre, "hash", Rol.JURADO), null);
    }

    private static PiezaMusical pieza(TipoPieza tipo) {
        return new PiezaMusical("Pieza " + tipo, tipo, null);
    }

    @Test
    void soloActuanLasInscripcionesPresentadas() {
        Inscripcion borrador = new Inscripcion(edicion, TestDatos.agrupacion("Otra", Modalidad.CORO),
                BASES.fianza(Modalidad.CORO), TestDatos.HOY);
        assertThatThrownBy(() -> new Actuacion(jornada, borrador)).isInstanceOf(ActuacionException.class);
        assertThat(new Actuacion(jornada, inscripcion).getOrdenActuacion()).isEmpty();
    }

    @Test
    void jornadaEInscripcionDebenSerDeLaMismaEdicion() {
        Edicion otra = new Edicion(2028, "Bases",
                new com.iwcarnaval.edicion.PlazoInscripcion(LocalDate.of(2027, 1, 10), LocalDate.of(2027, 1, 31)));
        Inscripcion deOtraEdicion = TestDatos.completa(otra, TestDatos.agrupacion("Otra", Modalidad.COMPARSA));
        assertThatThrownBy(() -> new Actuacion(jornada, deOtraEdicion)).isInstanceOf(ActuacionException.class);
    }

    @Test
    void ordenPositivo() {
        Actuacion actuacion = new Actuacion(jornada, inscripcion);
        actuacion.asignarOrden(3);
        assertThat(actuacion.getOrdenActuacion()).contains(3);
        assertThatThrownBy(() -> actuacion.asignarOrden(0)).isInstanceOf(ActuacionException.class);
    }

    @Test
    void elTiempoEnEscenaNoSuperaLos45Minutos() {
        Actuacion actuacion = new Actuacion(jornada, inscripcion);
        actuacion.registrarTiempos(10, 35);                                     // 45: justo el máximo
        assertThat(actuacion.getMinutosMontaje()).contains(10);
        assertThat(actuacion.getMinutosActuacion()).contains(35);
        assertThatThrownBy(() -> actuacion.registrarTiempos(10, 36))
                .isInstanceOf(ActuacionException.class).hasMessageContaining("45");
        assertThatThrownBy(() -> actuacion.registrarTiempos(-1, 20)).isInstanceOf(ActuacionException.class);
        assertThatThrownBy(() -> actuacion.registrarTiempos(5, 0)).isInstanceOf(ActuacionException.class);
    }

    @Test
    void repertorioDeChirigotaYComparsa() {
        Actuacion actuacion = new Actuacion(jornada, inscripcion);
        var reglas = BASES.reglas(Modalidad.CHIRIGOTA);
        assertThat(actuacion.faltantesRepertorio(reglas)).hasSize(4);

        for (TipoPieza tipo : List.of(TipoPieza.PRESENTACION, TipoPieza.PASODOBLE, TipoPieza.PASODOBLE,
                TipoPieza.CUPLE, TipoPieza.CUPLE, TipoPieza.POPURRI)) {
            actuacion.agregarPieza(new PiezaMusical("Pieza " + Math.random(), tipo, null));
        }
        assertThat(actuacion.faltantesRepertorio(reglas)).isEmpty();
    }

    @Test
    void repertorioDeCoroLlevaTangosEnLugarDePasodobles() {
        Agrupacion coro = TestDatos.agrupacion("Coro", Modalidad.CORO);
        Actuacion actuacion = new Actuacion(jornada, TestDatos.completa(edicion, coro));
        var reglas = BASES.reglas(Modalidad.CORO);
        assertThat(actuacion.faltantesRepertorio(reglas)).anyMatch(f -> f.contains("tango"));
        assertThat(actuacion.faltantesRepertorio(reglas)).noneMatch(f -> f.contains("pasodoble"));
    }

    @Test
    void repertorioDeCuartetoAdmiteTemaLibreOPopurri() {
        Agrupacion cuarteto = TestDatos.agrupacion("Cuarteto", Modalidad.CUARTETO);
        var reglas = BASES.reglas(Modalidad.CUARTETO);
        Actuacion conTemaLibre = new Actuacion(jornada, TestDatos.completa(edicion, cuarteto));
        Actuacion conPopurri = new Actuacion(jornada, TestDatos.completa(edicion, TestDatos.agrupacion("Cuarteto B", Modalidad.CUARTETO)));
        for (Actuacion a : List.of(conTemaLibre, conPopurri)) {
            a.agregarPieza(new PiezaMusical("Parodia", TipoPieza.PARODIA, null));
            a.agregarPieza(new PiezaMusical("Cuplé uno", TipoPieza.CUPLE, null));
            a.agregarPieza(new PiezaMusical("Cuplé dos", TipoPieza.CUPLE, null));
        }
        assertThat(conTemaLibre.faltantesRepertorio(reglas)).hasSize(1);
        conTemaLibre.agregarPieza(new PiezaMusical("Libre", TipoPieza.TEMA_LIBRE, null));
        conPopurri.agregarPieza(new PiezaMusical("Popurrí", TipoPieza.POPURRI, null));
        assertThat(conTemaLibre.faltantesRepertorio(reglas)).isEmpty();
        assertThat(conPopurri.faltantesRepertorio(reglas)).isEmpty();
    }

    @Test
    void noCabenMasPiezasDeUnTipoQueLasQueAdmitenLasBases() {
        Actuacion actuacion = new Actuacion(jornada, inscripcion);
        var reglas = BASES.reglas(Modalidad.CHIRIGOTA);
        actuacion.agregarPieza(pieza(TipoPieza.POPURRI));
        assertThat(actuacion.admitePieza(pieza(TipoPieza.POPURRI), reglas)).isFalse();
        assertThat(actuacion.admitePieza(pieza(TipoPieza.PASODOBLE), reglas)).isTrue();
        assertThat(actuacion.admitePieza(pieza(TipoPieza.TANGO), reglas)).isFalse();   // la chirigota no lleva tangos
    }

    @Test
    void puntuacionTotalEsLaMediaDeLasNotas() {
        Actuacion actuacion = new Actuacion(jornada, inscripcion);
        assertThat(actuacion.getPuntuacionTotal()).isEmpty();
        actuacion.puntuar(jurado("A"), Nota.de("8"), null);
        actuacion.puntuar(jurado("B"), Nota.de("7.5"), "Muy buena presentación");
        assertThat(actuacion.getPuntuacionTotal()).contains(Nota.de("7.75"));
    }

    @Test
    void unJuradoPuntuaUnaSolaVez() {
        Actuacion actuacion = new Actuacion(jornada, inscripcion);
        Jurado jurado = jurado("A");
        actuacion.puntuar(jurado, Nota.de("8"), null);
        assertThatThrownBy(() -> actuacion.puntuar(jurado, Nota.de("9"), null)).isInstanceOf(ActuacionException.class);
    }

    @Test
    void conLaEdicionCerradaNoSePuntua() {
        Actuacion actuacion = new Actuacion(jornada, inscripcion);
        edicion.cerrar();
        assertThatThrownBy(() -> actuacion.puntuar(jurado("A"), Nota.de("8"), null))
                .isInstanceOf(EdicionCerradaException.class);
    }

    @Test
    void elJuradoNecesitaCuentaConRolJurado() {
        Usuario admin = new Usuario("admin", "hash", Rol.MUNICIPAL);
        assertThatThrownBy(() -> new Jurado(new Persona("A", "B"), admin, null))
                .isInstanceOf(Jurado.JuradoInvalidoException.class);
    }

    @Test
    void laPiezaPremiadaNecesitaDetalle() {
        PiezaMusical pieza = pieza(TipoPieza.PASODOBLE);
        assertThatThrownBy(() -> pieza.otorgarPremio(" ")).isInstanceOf(IllegalArgumentException.class);
        pieza.otorgarPremio("Mejor pasodoble");
        assertThat(pieza.isTienePremio()).isTrue();
        pieza.retirarPremio();
        assertThat(pieza.getDetallePremio()).isNull();
    }
}
