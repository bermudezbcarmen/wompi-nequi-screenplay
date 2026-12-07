package com.wompi.automation.questions;

import com.wompi.automation.actors.Actor;
import com.wompi.automation.actors.ActorMemory;
import io.restassured.response.Response;

import java.util.List;

/** Acceso común a la última respuesta que recibió el actor, para que cada pregunta no repita las validaciones. */
final class LastResponse {

    private LastResponse() {
    }

    static Response de(Actor actor) {
        return actor.recordadoObligatorio(ActorMemory.ULTIMA_RESPUESTA);
    }

    /** Texto en la ruta JSON indicada; null si el cuerpo no es JSON o la ruta no existe. */
    static String texto(Response respuesta, String ruta) {
        try {
            return respuesta.jsonPath().getString(ruta);
        } catch (RuntimeException cuerpoNoJson) {
            return null;
        }
    }

    /** Lista de textos en la ruta JSON indicada; vacía si el cuerpo no es JSON o la ruta no existe. */
    static List<String> lista(Response respuesta, String ruta) {
        try {
            List<String> valores = respuesta.jsonPath().getList(ruta, String.class);
            return valores == null ? List.of() : valores;
        } catch (RuntimeException cuerpoNoJson) {
            return List.of();
        }
    }
}
