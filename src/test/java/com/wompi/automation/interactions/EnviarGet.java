package com.wompi.automation.interactions;

import com.wompi.automation.abilities.ConsumirApi;
import com.wompi.automation.actors.Actor;
import com.wompi.automation.actors.Memoria;
import io.restassured.response.Response;

/** Envía una petición GET con la habilidad ConsumirApi y guarda la respuesta en la memoria del actor. */
public class EnviarGet implements Interaction {

    private final String ruta;
    private String llave;

    private EnviarGet(String ruta) {
        this.ruta = ruta;
    }

    public static EnviarGet a(String ruta) {
        return new EnviarGet(ruta);
    }

    /** Llave Bearer; si no se indica, la petición se envía sin autenticación. */
    public EnviarGet conLlave(String llave) {
        this.llave = llave;
        return this;
    }

    @Override
    public void ejecutarComo(Actor actor) {
        ConsumirApi api = actor.habilidad(ConsumirApi.class);
        Response respuesta = api.solicitud(llave).when().get(api.urlDe(ruta));
        actor.recordar(Memoria.ULTIMA_RESPUESTA, respuesta);
    }
}
