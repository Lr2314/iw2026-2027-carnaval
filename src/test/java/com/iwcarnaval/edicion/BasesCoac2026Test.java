package com.iwcarnaval.edicion;

import com.iwcarnaval.agrupacion.Instrumento;
import com.iwcarnaval.agrupacion.Modalidad;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;

import static org.assertj.core.api.Assertions.assertThat;

/** Las cifras de las bases del concurso para la categoría de adultos. */
class BasesCoac2026Test {

    private final BasesCoac2026 bases = new BasesCoac2026();

    @Test
    void fianzaSegunModalidad() {
        assertThat(bases.fianza(Modalidad.CORO)).isEqualByComparingTo(new BigDecimal("300.00"));
        assertThat(bases.fianza(Modalidad.CHIRIGOTA)).isEqualByComparingTo(new BigDecimal("300.00"));
        assertThat(bases.fianza(Modalidad.COMPARSA)).isEqualByComparingTo(new BigDecimal("300.00"));
        assertThat(bases.fianza(Modalidad.CUARTETO)).isEqualByComparingTo(new BigDecimal("150.00"));
    }

    @Test
    void limitesDeComponentes() {
        assertThat(bases.reglas(Modalidad.CORO)).extracting(ReglasModalidad::minComponentes,
                ReglasModalidad::maxComponentes, ReglasModalidad::maxTeatro, ReglasModalidad::minCuerdasVoz)
                .containsExactly(18, 35, 63, 3);
        assertThat(bases.reglas(Modalidad.CHIRIGOTA)).extracting(ReglasModalidad::minComponentes,
                ReglasModalidad::maxComponentes, ReglasModalidad::maxTeatro).containsExactly(7, 12, 26);
        assertThat(bases.reglas(Modalidad.COMPARSA)).extracting(ReglasModalidad::minComponentes,
                ReglasModalidad::maxComponentes, ReglasModalidad::maxTeatro, ReglasModalidad::minCuerdasVoz)
                .containsExactly(10, 15, 30, 2);
        assertThat(bases.reglas(Modalidad.CUARTETO)).extracting(ReglasModalidad::minComponentes,
                ReglasModalidad::maxComponentes, ReglasModalidad::maxTeatro).containsExactly(3, 5, 15);
    }

    @Test
    void laChirigotaExigeBomboConPlatillosYCaja() {
        assertThat(bases.reglas(Modalidad.CHIRIGOTA).instrumentosObligatorios())
                .containsExactlyInAnyOrder(Instrumento.BOMBO_CON_PLATILLOS, Instrumento.CAJA);
        assertThat(bases.reglas(Modalidad.CORO).instrumentosObligatorios()).isEmpty();
    }

    @Test
    void tiempoMaximoYAntelacionDelProyecto() {
        assertThat(BasesCoac2026.MAX_MINUTOS_ESCENA).isEqualTo(45);
        assertThat(BasesCoac2026.DIAS_ANTELACION_PROYECTO).isEqualTo(30);
    }
}
