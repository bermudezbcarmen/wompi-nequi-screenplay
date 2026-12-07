package com.wompi.automation.testdata;

import com.wompi.automation.config.EnvConfig;
import com.wompi.automation.models.TransactionRequest;
import com.wompi.automation.utils.IntegritySignature;

import java.math.BigDecimal;

/**
 * Arma el cuerpo de POST /transactions a partir de un dataset, el .env y los valores de ejecución
 * (referencia y token de aceptación). Separa "cómo se construye el dato" de "qué hace el actor":
 * la tarea CreateNequiTransaction solo orquesta.
 */
public final class TransactionRequestFactory {

    private static final String TIPO_METODO_PAGO = "NEQUI"; // constante del protocolo, no un dato de prueba
    private static final String FORMATO_LLAVE_INTEGRIDAD = "^(stagtest|test|prod)_integrity_[A-Za-z0-9]+$";

    private TransactionRequestFactory() {
    }

    public static TransactionRequest construir(TransactionTestData datos, String referencia, String tokenAceptacion) {
        BigDecimal monto = new BigDecimal(datos.montoEnCentavos());
        String celular = datos.celular() != null ? datos.celular()
                : EnvConfig.requerir(variableDelCelular(datos.tipoCelular()));
        String firma = datos.firma() != null ? datos.firma() : firmar(referencia, monto, datos.moneda());

        return new TransactionRequest(
                tokenAceptacion, monto, datos.moneda(), firma, datos.correo(), referencia,
                new TransactionRequest.PaymentMethod(TIPO_METODO_PAGO, celular));
    }

    /** Llave Bearer para crear la transacción; null si el dataset pide enviarla sin autenticación. */
    public static String llaveDeAutenticacion(TransactionTestData datos) {
        if (datos.omiteAutenticacion()) {
            return null;
        }
        return datos.llavePrivada() != null ? datos.llavePrivada() : EnvConfig.requerir("WOMPI_PRIVATE_KEY");
    }

    private static String firmar(String referencia, BigDecimal monto, String moneda) {
        String llaveIntegridad = EnvConfig.requerir("WOMPI_INTEGRITY_KEY");
        if (!llaveIntegridad.matches(FORMATO_LLAVE_INTEGRIDAD)) {
            // Nunca se imprime la llave: solo su longitud, suficiente para detectar comillas o espacios de más.
            throw new IllegalStateException("WOMPI_INTEGRITY_KEY no tiene el formato esperado "
                    + "(stagtest_integrity_...). Longitud actual: " + llaveIntegridad.length()
                    + ". Revisa el archivo .env.");
        }
        return IntegritySignature.calcular(referencia, monto.toPlainString(), moneda, llaveIntegridad);
    }

    private static String variableDelCelular(String tipoCelular) {
        return switch (tipoCelular == null ? "" : tipoCelular) {
            case "APROBADO" -> "NEQUI_PHONE_APPROVED";
            case "RECHAZADO" -> "NEQUI_PHONE_DECLINED";
            default -> throw new IllegalArgumentException(
                    "tipoCelular debe ser APROBADO o RECHAZADO en el dataset, pero fue: " + tipoCelular);
        };
    }
}
