package com.wompi.automation.interactions;

import com.wompi.automation.abilities.ConsumirApi;
import com.wompi.automation.actors.Actor;
import com.wompi.automation.actors.Memoria;
import com.wompi.automation.utils.Json;
import io.restassured.response.Response;

/** Envía una petición POST con cuerpo JSON y guarda la respuesta en la memoria del actor. */
public class EnviarPost implements Interaction {

    private final String ruta;
    private Object cuerpo;
    private String llave;

    private EnviarPost(String ruta) {
        this.ruta = ruta;
    }

    public static EnviarPost a(String ruta) {
        return new EnviarPost(ruta);
    }

    public EnviarPost conCuerpo(Object cuerpo) {
        this.cuerpo = cuerpo;
        return this;
    }

    /** Llave Bearer; si no se indica, la petición se envía sin autenticación. */
    public EnviarPost conLlave(String llave) {
        this.llave = llave;
        return this;
    }

    @Override
    public void ejecutarComo(Actor actor) {
        ConsumirApi api = actor.habilidad(ConsumirApi.class);
        Response respuesta = api.solicitud(llave).body(Json.aTexto(cuerpo)).when().post(api.urlDe(ruta));
        actor.recordar(Memoria.ULTIMA_RESPUESTA, respuesta);
    }
}
