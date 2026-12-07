package com.wompi.automation.questions;

import com.wompi.automation.actors.Actor;
import com.wompi.automation.actors.Memoria;
import com.wompi.automation.actors.Question;
import com.wompi.automation.models.TransactionResponse;
import com.wompi.automation.utils.Json;
import io.restassured.response.Response;

/** Datos de la transacción devueltos en la última respuesta. */
public class DatosDeLaTransaccion implements Question<TransactionResponse.Data> {

    public static DatosDeLaTransaccion ultimos() {
        return new DatosDeLaTransaccion();
    }

    @Override
    public TransactionResponse.Data respondidaPor(Actor actor) {
        Response respuesta = actor.recordado(Memoria.ULTIMA_RESPUESTA, Response.class);
        if (respuesta == null) {
            throw new IllegalStateException("El actor aún no ha recibido ninguna respuesta.");
        }
        return Json.intentarLeer(respuesta.asString(), TransactionResponse.class)
                .map(TransactionResponse::data)
                .orElse(null);
    }
}
