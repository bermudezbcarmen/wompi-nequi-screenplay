package com.wompi.automation.questions;

import com.wompi.automation.actors.Actor;
import com.wompi.automation.actors.Memoria;
import com.wompi.automation.actors.Question;
import com.wompi.automation.models.ErrorResponse;
import com.wompi.automation.utils.Json;
import io.restassured.response.Response;

/** Indica si la última respuesta trae un detalle de error. */
public class DetalleDelError implements Question<Boolean> {

    public static DetalleDelError presente() {
        return new DetalleDelError();
    }

    @Override
    public Boolean respondidaPor(Actor actor) {
        Response respuesta = actor.recordado(Memoria.ULTIMA_RESPUESTA, Response.class);
        if (respuesta == null) {
            throw new IllegalStateException("El actor aún no ha recibido ninguna respuesta.");
        }
        return Json.intentarLeer(respuesta.asString(), ErrorResponse.class)
                .map(ErrorResponse::tieneDetalle)
                .orElse(false);
    }
}
