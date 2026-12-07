package com.wompi.automation.questions;

import com.wompi.automation.actors.Actor;
import com.wompi.automation.actors.ActorMemory;
import com.wompi.automation.actors.Question;
import io.restassured.response.Response;

/** Código HTTP de la última respuesta. */
public class ResponseCode implements Question<Integer> {

    public static ResponseCode ultimo() {
        return new ResponseCode();
    }

    @Override
    public Integer respondidaPor(Actor actor) {
        Response respuesta = actor.recordado(ActorMemory.ULTIMA_RESPUESTA, Response.class);
        if (respuesta == null) {
            throw new IllegalStateException("El actor aún no ha recibido ninguna respuesta.");
        }
        return respuesta.statusCode();
    }
}
