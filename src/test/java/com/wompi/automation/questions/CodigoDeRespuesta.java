package com.wompi.automation.questions;

import com.wompi.automation.actors.Actor;
import com.wompi.automation.actors.Memoria;
import com.wompi.automation.actors.Question;
import io.restassured.response.Response;

/** Código HTTP de la última respuesta. */
public class CodigoDeRespuesta implements Question<Integer> {

    public static CodigoDeRespuesta ultimo() {
        return new CodigoDeRespuesta();
    }

    @Override
    public Integer respondidaPor(Actor actor) {
        Response respuesta = actor.recordado(Memoria.ULTIMA_RESPUESTA, Response.class);
        if (respuesta == null) {
            throw new IllegalStateException("El actor aún no ha recibido ninguna respuesta.");
        }
        return respuesta.statusCode();
    }
}
