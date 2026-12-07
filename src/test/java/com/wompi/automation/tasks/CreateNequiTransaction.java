package com.wompi.automation.tasks;

import com.wompi.automation.actors.Actor;
import com.wompi.automation.actors.ActorMemory;
import com.wompi.automation.actors.Task;
import com.wompi.automation.config.EnvConfig;
import com.wompi.automation.interactions.PostRequest;
import com.wompi.automation.models.TransactionRequest;
import com.wompi.automation.models.TransactionResponse;
import com.wompi.automation.testdata.TestDataLoader;
import com.wompi.automation.testdata.TransactionTestData;
import com.wompi.automation.utils.IntegritySignature;
import com.wompi.automation.utils.ReferenceGenerator;
import com.wompi.automation.utils.Json;
import io.restassured.response.Response;

import java.math.BigDecimal;
import java.util.logging.Logger;

/**
 * Crea una transacción con Nequi usando un dataset de src/test/resources/testdata.
 * La tarea solo sabe CÓMO crear la transacción; los valores salen del dataset y del .env,
 * y el envío HTTP lo hace la interacción PostRequest.
 */
public class CreateNequiTransaction implements Task {

    private static final String TIPO_METODO_PAGO = "NEQUI"; // constante del protocolo, no un dato de prueba
    private static final Logger LOGGER = Logger.getLogger(CreateNequiTransaction.class.getName());

    private final TransactionTestData datos;
    private String referencia;
    private String tokenAceptacion;

    private CreateNequiTransaction(TransactionTestData datos) {
        this.datos = datos;
    }

    public static CreateNequiTransaction conLosDatos(String nombreDelDataset) {
        return new CreateNequiTransaction(TestDataLoader.nequi(nombreDelDataset));
    }

    /** La referencia se genera en ejecución (debe ser única); solo se fija a mano para probar duplicados. */
    public CreateNequiTransaction conReferencia(String referencia) {
        this.referencia = referencia;
        return this;
    }

    /** Fuerza un token de aceptación concreto (por ejemplo, uno ya usado). Tiene prioridad sobre el del dataset. */
    public CreateNequiTransaction conTokenDeAceptacion(String token) {
        this.tokenAceptacion = token;
        return this;
    }

    @Override
    public void ejecutarComo(Actor actor) {
        String referenciaFinal = referencia != null ? referencia : ReferenceGenerator.nueva();
        BigDecimal monto = new BigDecimal(datos.montoEnCentavos());
        String celular = datos.celular() != null ? datos.celular()
                : EnvConfig.requerir(variableDelCelular(datos.tipoCelular()));
        String firma = datos.firma() != null ? datos.firma() : calcularFirma(referenciaFinal, monto);
        String token = tokenAceptacion != null ? tokenAceptacion
                : (datos.omiteTokenDeAceptacion() ? null : actor.recordado(ActorMemory.TOKEN_ACEPTACION, String.class));

        TransactionRequest cuerpo = new TransactionRequest(
                token, monto, datos.moneda(), firma, datos.correo(), referenciaFinal,
                new TransactionRequest.PaymentMethod(TIPO_METODO_PAGO, celular));

        String llave = datos.omiteAutenticacion() ? null
                : (datos.llavePrivada() != null ? datos.llavePrivada() : EnvConfig.requerir("WOMPI_PRIVATE_KEY"));

        actor.intenta(PostRequest.a("transactions").conCuerpo(cuerpo).conLlave(llave));

        Response respuesta = actor.recordado(ActorMemory.ULTIMA_RESPUESTA, Response.class);
        actor.recordar(ActorMemory.ULTIMA_SOLICITUD, cuerpo);

        if (respuesta.statusCode() == 200 || respuesta.statusCode() == 201) {
            String transactionId = Json.intentarLeer(respuesta.asString(), TransactionResponse.class)
                    .map(TransactionResponse::data)
                    .map(TransactionResponse.Data::id)
                    .orElseThrow(() -> new IllegalStateException(
                            "La respuesta exitosa de la transacción no contiene data.id."));
            actor.recordar(ActorMemory.ID_TRANSACCION, transactionId);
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
        return IntegritySignature.calcular(referenciaFinal, monto.toPlainString(), datos.moneda(), llaveIntegridad);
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
