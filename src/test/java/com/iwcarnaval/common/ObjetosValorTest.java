package com.iwcarnaval.common;

import org.junit.jupiter.api.Test;

import java.math.BigDecimal;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

/** Pruebas de los objetos valor {@link Nota} y {@link Email} (sin Spring). */
class ObjetosValorTest {

    @Test
    void notaSeNormalizaADosDecimales() {
        assertThat(Nota.de("7.5").valor()).isEqualByComparingTo("7.50");
        assertThat(Nota.de("7.5")).isEqualTo(Nota.de("7.50")); // igualdad por valor
    }

    @Test
    void notaFueraDeRangoNoExiste() {
        assertThatThrownBy(() -> Nota.de("10.01")).isInstanceOf(Nota.NotaInvalidaException.class);
        assertThatThrownBy(() -> new Nota(new BigDecimal("-0.01"))).isInstanceOf(BusinessException.class);
    }

    @Test
    void notasSeComparan() {
        assertThat(Nota.de("8")).isGreaterThan(Nota.de("7.99"));
    }

    @Test
    void emailSeNormaliza() {
        assertThat(new Email("  Ana@Example.COM ").valor()).isEqualTo("ana@example.com");
    }

    @Test
    void emailInvalidoNoExiste() {
        assertThatThrownBy(() -> new Email("sin-arroba")).isInstanceOf(Email.EmailInvalidoException.class);
    }
}
