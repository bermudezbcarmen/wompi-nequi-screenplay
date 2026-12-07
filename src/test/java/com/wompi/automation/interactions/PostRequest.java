package com.wompi.automation.interactions;

import com.wompi.automation.abilities.ApiClient;
import com.wompi.automation.actors.Actor;
import com.wompi.automation.actors.ActorMemory;
import com.wompi.automation.utils.Json;
import io.restassured.response.Response;

/** Envía una petición POST con cuerpo JSON y guarda la respuesta en la memoria del actor. */
public class PostRequest implements Interaction {

    private final String ruta;
    private Object cuerpo;
    private String llave;

    private PostRequest(String ruta) {
        this.ruta = ruta;
    }

    public static PostRequest a(String ruta) {
        return new PostRequest(ruta);
    }

    public PostRequest conCuerpo(Object cuerpo) {
        this.cuerpo = cuerpo;
        return this;
    }

    /** Llave Bearer; si no se indica, la petición se envía sin autenticación. */
    public PostRequest conLlave(String llave) {
        this.llave = llave;
        return this;
    }

    @Override
    public void ejecutarComo(Actor actor) {
        ApiClient api = actor.habilidad(ApiClient.class);
        Response respuesta = api.solicitud(llave).body(Json.aTexto(cuerpo)).when().post(api.urlDe(ruta));
        actor.recordar(ActorMemory.ULTIMA_RESPUESTA, respuesta);
    }
}
