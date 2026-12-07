package com.wompi.automation.utils;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.util.HexFormat;

/**
 * Firma de integridad de Wompi: SHA-256 de la concatenación
 * referencia + monto en centavos + moneda + llave de integridad.
 * Verifica el orden exacto en la documentación oficial.
 */
public final class IntegritySignature {

    private IntegritySignature() {
    }

    public static String calcular(String referencia, String montoEnCentavos, String moneda, String llaveIntegridad) {
        String cadena = referencia + montoEnCentavos + moneda + llaveIntegridad;
        try {
            MessageDigest digest = MessageDigest.getInstance("SHA-256");
            byte[] hash = digest.digest(cadena.getBytes(StandardCharsets.UTF_8));
            return HexFormat.of().formatHex(hash);
        } catch (NoSuchAlgorithmException e) {
            throw new IllegalStateException("SHA-256 no está disponible", e);
        }
    }
}
