package com.wompi.automation.tasks;

import com.wompi.automation.actors.Actor;
import com.wompi.automation.actors.ActorMemory;
import com.wompi.automation.actors.Task;
import com.wompi.automation.config.EnvConfig;
import com.wompi.automation.interactions.GetRequest;
import com.wompi.automation.models.MerchantResponse;
import com.wompi.automation.utils.Json;
import io.restassured.response.Response;

/** Consulta el comercio con la llave pública y guarda el acceptance_token. */
public class GetAcceptanceToken implements Task {

    public static GetAcceptanceToken conLaLlavePublica() {
        return new GetAcceptanceToken();
    }

    @Override
    public void ejecutarComo(Actor actor) {
        String llavePublica = EnvConfig.requerir("WOMPI_PUBLIC_KEY");
        actor.intenta(GetRequest.a("merchants/" + llavePublica).conLlave(llavePublica));

        Response respuesta = actor.recordadoObligatorio(ActorMemory.ULTIMA_RESPUESTA);
        if (respuesta.statusCode() == 200) {
            actor.recordar(ActorMemory.TOKEN_ACEPTACION,
                    Json.leer(respuesta.asString(), MerchantResponse.class).tokenDeAceptacion());
        }
    }
}
