package com.wompi.automation.interactions;

import com.wompi.automation.abilities.ApiClient;
import com.wompi.automation.actors.Actor;
import com.wompi.automation.actors.ActorMemory;
import io.restassured.response.Response;

/** Envía una petición GET con la habilidad ApiClient y guarda la respuesta en la memoria del actor. */
public class GetRequest implements Interaction {

    private final String ruta;
    private String llave;

    private GetRequest(String ruta) {
        this.ruta = ruta;
    }

    public static GetRequest a(String ruta) {
        return new GetRequest(ruta);
    }

    /** Llave Bearer; si no se indica, la petición se envía sin autenticación. */
    public GetRequest conLlave(String llave) {
        this.llave = llave;
        return this;
    }

    @Override
    public void ejecutarComo(Actor actor) {
        ApiClient api = actor.habilidad(ApiClient.class);
        Response respuesta = api.solicitud(llave).when().get(api.urlDe(ruta));
        actor.recordar(ActorMemory.ULTIMA_RESPUESTA, respuesta);
    }
}
