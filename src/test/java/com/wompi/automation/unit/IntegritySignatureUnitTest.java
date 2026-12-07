package com.wompi.automation.unit;

import com.wompi.automation.utils.IntegritySignature;
import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;

/** Pruebas unitarias sin red: no necesitan credenciales ni el sandbox. */
class IntegritySignatureUnitTest {

    @Test
    void concatenaReferenciaMontoMonedaYLlaveEnEseOrden() {
        // Valor calculado de forma independiente: SHA-256 de "REF-123" + "2500000" + "COP" + "stagtest_integrity_abc".
        String esperado = "4e00221b68fc86b17bc087c50294494d52c70316d9968363dd1de1384eb5c972";
        assertThat(IntegritySignature.calcular("REF-123", "2500000", "COP", "stagtest_integrity_abc"))
                .isEqualTo(esperado);
    }

    @Test
    void cambiarElOrdenDeLosCamposCambiaLaFirma() {
        String correcta = IntegritySignature.calcular("REF-123", "2500000", "COP", "k");
        String montoYReferenciaInvertidos = IntegritySignature.calcular("2500000", "REF-123", "COP", "k");
        assertThat(correcta).isNotEqualTo(montoYReferenciaInvertidos).hasSize(64);
    }
}
