package com.wompi.automation.tasks;

import com.wompi.automation.actors.Actor;
import com.wompi.automation.actors.Memoria;
import com.wompi.automation.actors.Task;
import com.wompi.automation.config.EnvConfig;
import com.wompi.automation.interactions.EnviarPost;
import com.wompi.automation.models.TransactionRequest;
import com.wompi.automation.models.TransactionResponse;
import com.wompi.automation.testdata.DatosDePrueba;
import com.wompi.automation.testdata.TransaccionData;
import com.wompi.automation.utils.FirmaIntegridad;
import com.wompi.automation.utils.GeneradorReferencia;
import com.wompi.automation.utils.Json;
import io.restassured.response.Response;

import java.math.BigDecimal;
import java.util.logging.Logger;

/**
 * Crea una transacción con Nequi usando un dataset de src/test/resources/testdata.
 * La tarea solo sabe CÓMO crear la transacción; los valores salen del dataset y del .env,
 * y el envío HTTP lo hace la interacción EnviarPost.
 */
public class CrearTransaccionNequi implements Task {

    private static final String TIPO_METODO_PAGO = "NEQUI"; // constante del protocolo, no un dato de prueba
    private static final Logger LOGGER = Logger.getLogger(CrearTransaccionNequi.class.getName());

    private final TransaccionData datos;
    private String referencia;
    private String tokenAceptacion;

    private CrearTransaccionNequi(TransaccionData datos) {
        this.datos = datos;
    }

    public static CrearTransaccionNequi conLosDatos(String nombreDelDataset) {
        return new CrearTransaccionNequi(DatosDePrueba.nequi(nombreDelDataset));
    }

    /** La referencia se genera en ejecución (debe ser única); solo se fija a mano para probar duplicados. */
    public CrearTransaccionNequi conReferencia(String referencia) {
        this.referencia = referencia;
        return this;
    }

    /** Fuerza un token de aceptación concreto (por ejemplo, uno ya usado). Tiene prioridad sobre el del dataset. */
    public CrearTransaccionNequi conTokenDeAceptacion(String token) {
        this.tokenAceptacion = token;
        return this;
    }

    @Override
    public void ejecutarComo(Actor actor) {
        String referenciaFinal = referencia != null ? referencia : GeneradorReferencia.nueva();
        BigDecimal monto = new BigDecimal(datos.montoEnCentavos());
        String celular = datos.celular() != null ? datos.celular()
                : EnvConfig.requerir(variableDelCelular(datos.tipoCelular()));
        String firma = datos.firma() != null ? datos.firma() : calcularFirma(referenciaFinal, monto);
        String token = tokenAceptacion != null ? tokenAceptacion
                : (datos.omiteTokenDeAceptacion() ? null : actor.recordado(Memoria.TOKEN_ACEPTACION, String.class));

        TransactionRequest cuerpo = new TransactionRequest(
                token, monto, datos.moneda(), firma, datos.correo(), referenciaFinal,
                new TransactionRequest.PaymentMethod(TIPO_METODO_PAGO, celular));

        String llave = datos.omiteAutenticacion() ? null
                : (datos.llavePrivada() != null ? datos.llavePrivada() : EnvConfig.requerir("WOMPI_PRIVATE_KEY"));

        actor.intenta(EnviarPost.a("transactions").conCuerpo(cuerpo).conLlave(llave));

        Response respuesta = actor.recordado(Memoria.ULTIMA_RESPUESTA, Response.class);
        actor.recordar(Memoria.ULTIMA_SOLICITUD, cuerpo);

        if (respuesta.statusCode() == 200 || respuesta.statusCode() == 201) {
            String transactionId = Json.intentarLeer(respuesta.asString(), TransactionResponse.class)
                    .map(TransactionResponse::data)
                    .map(TransactionResponse.Data::id)
                    .orElseThrow(() -> new IllegalStateException(
                            "La respuesta exitosa de la transacción no contiene data.id."));
            actor.recordar(Memoria.ID_TRANSACCION, transactionId);
            LOGGER.info(() -> "transaction_id=" + transactionId);
        }
    }

    private String calcularFirma(String referenciaFinal, BigDecimal monto) {
        String llaveIntegridad = EnvConfig.requerir("WOMPI_INTEGRITY_KEY");
        if (!llaveIntegridad.matches("^(stagtest|test|prod)_integrity_[A-Za-z0-9]+$")) {
            throw new IllegalStateException("WOMPI_INTEGRITY_KEY no tiene el formato esperado "
                    + "(stagtest_integrity_...). Longitud actual: " + llaveIntegridad.length()
                    + ". Revisa el archivo .env.");
        }
        return FirmaIntegridad.calcular(referenciaFinal, monto.toPlainString(), datos.moneda(), llaveIntegridad);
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
