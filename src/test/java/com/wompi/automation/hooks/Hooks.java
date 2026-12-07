package com.wompi.automation.hooks;

import com.wompi.automation.abilities.ApiClient;
import com.wompi.automation.actors.Actor;
import com.wompi.automation.actors.Cast;
import com.wompi.automation.actors.ActorMemory;
import com.wompi.automation.config.EnvConfig;
import io.cucumber.java.After;
import io.cucumber.java.Before;
import io.cucumber.java.Scenario;
import io.restassured.response.Response;

public class Hooks {

    @Before
    public void iniciarActor() {
        Cast.iniciar("Comercio", ApiClient.en(EnvConfig.requerir("WOMPI_BASE_URL")));
    }

    @After
    public void cerrar(Scenario escenario) {
        try {
            if (escenario.isFailed()) {
                // Adjunta al reporte la última respuesta para facilitar el diagnóstico (no incluye llaves).
                Actor actor = Cast.actual();
                Response respuesta = actor.recordado(ActorMemory.ULTIMA_RESPUESTA, Response.class);
                if (respuesta != null) {
                    escenario.attach("HTTP " + respuesta.statusCode() + "\n" + respuesta.asString(),
                            "text/plain", "Última respuesta de la API");
                }
            }
        } catch (IllegalStateException sinActor) {
            // El actor no se creó (por ejemplo, faltan variables de entorno); no hay nada que adjuntar.
        } finally {
            Cast.limpiar();
        }
    }
}
