package com.wompi.automation.unit;

import com.wompi.automation.utils.Polling;
import org.junit.jupiter.api.Test;

import java.time.Duration;
import java.util.concurrent.atomic.AtomicInteger;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class PollingUnitTest {

    @Test
    void terminaEnCuantoSeCumpleLaCondicion() {
        AtomicInteger consultas = new AtomicInteger();
        Polling.Resultado<Integer> resultado = Polling.esperarHasta(
                consultas::incrementAndGet, valor -> valor >= 3, Duration.ofSeconds(5), Duration.ofMillis(5));

        assertThat(resultado.condicionCumplida()).isTrue();
        assertThat(resultado.valor()).isEqualTo(3);
        assertThat(resultado.intentos()).isEqualTo(3);
    }

    @Test
    void informaQueNoSeCumplioCuandoVenceElLimite() {
        Polling.Resultado<String> resultado = Polling.esperarHasta(
                () -> "PENDING", "APPROVED"::equals, Duration.ofMillis(50), Duration.ofMillis(10));

        assertThat(resultado.condicionCumplida()).isFalse();
        assertThat(resultado.valor()).isEqualTo("PENDING");
        assertThat(resultado.intentos()).isGreaterThan(1);
    }

    @Test
    void rechazaUnIntervaloInvalido() {
        assertThatThrownBy(() -> Polling.esperarHasta(() -> 1, v -> true, Duration.ofSeconds(1), Duration.ZERO))
                .isInstanceOf(IllegalArgumentException.class);
    }
}
