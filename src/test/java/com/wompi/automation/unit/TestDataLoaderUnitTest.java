package com.wompi.automation.unit;

import com.wompi.automation.testdata.TestDataLoader;
import com.wompi.automation.testdata.TransactionTestData;
import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class TestDataLoaderUnitTest {

    @Test
    void unDatasetHeredaLoQueNoDeclaraDeBase() {
        TransactionTestData rechazada = TestDataLoader.nequi("rechazada");

        assertThat(rechazada.tipoCelular()).isEqualTo("RECHAZADO");
        assertThat(rechazada.montoEnCentavos()).isEqualTo(TestDataLoader.nequi("base").montoEnCentavos());
        assertThat(rechazada.omiteAutenticacion()).isFalse();
    }

    @Test
    void cadaNegativoCambiaSoloUnDato() {
        TransactionTestData base = TestDataLoader.nequi("base");
        TransactionTestData montoCero = TestDataLoader.nequi("monto_cero");

        assertThat(montoCero.montoEnCentavos()).isEqualTo("0");
        assertThat(montoCero.moneda()).isEqualTo(base.moneda());
        assertThat(montoCero.correo()).isEqualTo(base.correo());
    }

    @Test
    void unDatasetInexistenteFallaListandoLosDisponibles() {
        assertThatThrownBy(() -> TestDataLoader.nequi("no_existe"))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessageContaining("Disponibles");
    }
}
