package com.wompi.automation.questions;

import com.wompi.automation.actors.Actor;
import com.wompi.automation.actors.ActorMemory;
import com.wompi.automation.actors.Question;
import com.wompi.automation.models.TransactionResponse;
import com.wompi.automation.utils.Json;
import io.restassured.response.Response;

/** Datos de la transacción devueltos en la última respuesta. */
public class TransactionDetails implements Question<TransactionResponse.Data> {

    public static TransactionDetails ultimos() {
        return new TransactionDetails();
    }

    @Override
    public TransactionResponse.Data respondidaPor(Actor actor) {
        Response respuesta = actor.recordado(ActorMemory.ULTIMA_RESPUESTA, Response.class);
        if (respuesta == null) {
            throw new IllegalStateException("El actor aún no ha recibido ninguna respuesta.");
        }
        return Json.intentarLeer(respuesta.asString(), TransactionResponse.class)
                .map(TransactionResponse::data)
                .orElse(null);
    }
}
