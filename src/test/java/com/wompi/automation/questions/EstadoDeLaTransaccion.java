package com.wompi.automation.questions;

import com.wompi.automation.actors.Actor;
import com.wompi.automation.actors.Memoria;
import com.wompi.automation.actors.Question;
import com.wompi.automation.models.TransactionResponse;
import com.wompi.automation.utils.Json;
import io.restassured.response.Response;

/** Estado (status) de la transacción en la última respuesta. */
public class EstadoDeLaTransaccion implements Question<String> {

    public static EstadoDeLaTransaccion actual() {
        return new EstadoDeLaTransaccion();
    }

    @Override
    public String respondidaPor(Actor actor) {
        Response respuesta = actor.recordado(Memoria.ULTIMA_RESPUESTA, Response.class);
        if (respuesta == null) {
            throw new IllegalStateException("El actor aún no ha recibido ninguna respuesta.");
        }
        return Json.intentarLeer(respuesta.asString(), TransactionResponse.class)
                .map(TransactionResponse::data)
                .map(TransactionResponse.Data::status)
                .orElse("SIN_ESTADO (HTTP " + respuesta.statusCode() + ")");
    }
}
