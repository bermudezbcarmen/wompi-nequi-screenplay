package com.wompi.automation.tasks;

import com.wompi.automation.actors.Actor;
import com.wompi.automation.actors.ActorMemory;
import com.wompi.automation.actors.Task;
import com.wompi.automation.interactions.PostRequest;
import com.wompi.automation.models.TransactionRequest;
import com.wompi.automation.models.TransactionResponse;
import com.wompi.automation.testdata.TestDataLoader;
import com.wompi.automation.testdata.TransactionRequestFactory;
import com.wompi.automation.testdata.TransactionTestData;
import com.wompi.automation.utils.Json;
import com.wompi.automation.utils.ReferenceGenerator;
import io.restassured.response.Response;

import java.util.logging.Logger;

/**
 * Crea una transacción con Nequi usando un dataset de src/test/resources/testdata.
 * La tarea solo orquesta: la construcción del cuerpo la hace TransactionRequestFactory
 * y el envío HTTP lo hace la interacción PostRequest.
 */
public class CreateNequiTransaction implements Task {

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
        TransactionRequest cuerpo = TransactionRequestFactory.construir(
                datos, referenciaFinal, tokenAUsar(actor));

        actor.intenta(PostRequest.a("transactions")
                .conCuerpo(cuerpo)
                .conLlave(TransactionRequestFactory.llaveDeAutenticacion(datos)));

        actor.recordar(ActorMemory.ULTIMA_SOLICITUD, cuerpo);
        recordarIdSiFueCreada(actor, actor.recordadoObligatorio(ActorMemory.ULTIMA_RESPUESTA));
    }

    private String tokenAUsar(Actor actor) {
        if (tokenAceptacion != null) {
            return tokenAceptacion;
        }
        return datos.omiteTokenDeAceptacion() ? null : actor.recordado(ActorMemory.TOKEN_ACEPTACION);
    }

    private static void recordarIdSiFueCreada(Actor actor, Response respuesta) {
        if (respuesta.statusCode() != 200 && respuesta.statusCode() != 201) {
            return;
        }
        String transactionId = Json.intentarLeer(respuesta.asString(), TransactionResponse.class)
                .map(TransactionResponse::data)
                .map(TransactionResponse.Data::id)
                .orElseThrow(() -> new IllegalStateException(
                        "La respuesta exitosa de la transacción no contiene data.id."));
        actor.recordar(ActorMemory.ID_TRANSACCION, transactionId);
        LOGGER.info(() -> "transaction_id=" + transactionId);
    }
}
