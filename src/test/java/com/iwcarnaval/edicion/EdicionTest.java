package com.iwcarnaval.edicion;

import org.junit.jupiter.api.Test;

import java.time.LocalDate;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

/** Reglas de {@link Edicion}, {@link PlazoInscripcion} y {@link Jornada} (sin Spring). */
class EdicionTest {

    private static final LocalDate INICIO = LocalDate.of(2027, 1, 10);
    private static final LocalDate FIN = LocalDate.of(2027, 1, 31);

    private Edicion edicion() {
        return new Edicion(2027, "Bases", new PlazoInscripcion(INICIO, FIN));
    }

    @Test
    void plazoConFinAnteriorAlInicioNoExiste() {
        assertThatThrownBy(() -> new PlazoInscripcion(FIN, INICIO))
                .isInstanceOf(PlazoInscripcion.PlazoInvalidoException.class);
    }

    @Test
    void plazoIncluyeSusExtremos() {
        PlazoInscripcion plazo = new PlazoInscripcion(INICIO, FIN);
        assertThat(plazo.contiene(INICIO)).isTrue();
        assertThat(plazo.contiene(FIN)).isTrue();
        assertThat(plazo.contiene(FIN.plusDays(1))).isFalse();
    }

    @Test
    void admiteInscripcionesSoloDentroDelPlazo() {
        Edicion edicion = edicion();
        assertThat(edicion.admiteInscripciones(INICIO.plusDays(1))).isTrue();
        assertThat(edicion.admiteInscripciones(INICIO.minusDays(1))).isFalse();
        assertThatThrownBy(() -> edicion.asegurarAdmiteInscripciones(FIN.plusDays(1)))
                .isInstanceOf(PlazoCerradoException.class);
    }

    @Test
    void edicionCerradaNoSeModifica() {
        Edicion edicion = edicion();
        edicion.cerrar();

        assertThat(edicion.isCerrada()).isTrue();
        assertThat(edicion.admiteInscripciones(INICIO.plusDays(1))).isFalse();
        assertThatThrownBy(() -> edicion.setBases("otras")).isInstanceOf(EdicionCerradaException.class);
        assertThatThrownBy(edicion::cerrar).isInstanceOf(EdicionCerradaException.class);
    }

    @Test
    void noSePuedeCrearJornadaEnEdicionCerrada() {
        Edicion edicion = edicion();
        edicion.cerrar();
        assertThatThrownBy(() -> new Jornada(edicion, LocalDate.of(2027, 2, 1), Fase.FINAL))
                .isInstanceOf(EdicionCerradaException.class);
    }

    @Test
    void anioAnteriorAlMinimoSeRechaza() {
        assertThatThrownBy(() -> new Edicion(1800, "", new PlazoInscripcion(INICIO, FIN)))
                .isInstanceOf(IllegalArgumentException.class);
    }
}
