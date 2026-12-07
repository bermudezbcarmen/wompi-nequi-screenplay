package com.wompi.automation.tasks;

import com.wompi.automation.abilities.ConsumirApi;
import com.wompi.automation.actors.Actor;
import com.wompi.automation.actors.Memoria;
import com.wompi.automation.actors.Task;
import com.wompi.automation.config.EnvConfig;
import com.wompi.automation.models.TransactionResponse;
import com.wompi.automation.utils.Json;
import com.wompi.automation.utils.Polling;
import io.restassured.response.Response;

import java.time.Duration;

/** Consulta una transacción por id; opcionalmente espera (polling) hasta un estado final. */
public class ConsultarTransaccion implements Task {

    private final String id;
    private boolean hastaEstadoFinal;

    private ConsultarTransaccion(String id) {
        this.id = id;
    }

    /** Consulta la última transacción creada por el actor. */
    public static ConsultarTransaccion creada() {
        return new ConsultarTransaccion(null);
    }

    public static ConsultarTransaccion conId(String id) {
        return new ConsultarTransaccion(id);
    }

    public ConsultarTransaccion hastaEstadoFinal() {
        this.hastaEstadoFinal = true;
        return this;
    }

    @Override
    public void ejecutarComo(Actor actor) {
        String idFinal = id != null ? id : actor.recordado(Memoria.ID_TRANSACCION, String.class);
        if (idFinal == null) {
            throw new IllegalStateException("No hay un id de transacción: la creación no devolvió un id.");
        }

        // Se usa la llave pública; si la API exige otra llave para esta consulta, ajustar aquí.
        String llavePublica = EnvConfig.requerir("WOMPI_PUBLIC_KEY");
        ConsumirApi api = actor.habilidad(ConsumirApi.class);

        Response respuesta;
        if (hastaEstadoFinal) {
            Duration limite = Duration.ofSeconds(EnvConfig.obtenerEntero("POLL_TIMEOUT_SECONDS", 60));
            Duration intervalo = Duration.ofSeconds(EnvConfig.obtenerEntero("POLL_INTERVAL_SECONDS", 3));
            respuesta = Polling.esperarHasta(
                    () -> api.get("transactions/" + idFinal, llavePublica),
                    ConsultarTransaccion::esEstadoFinal, limite, intervalo);
        } else {
            respuesta = api.get("transactions/" + idFinal, llavePublica);
        }
        actor.recordar(Memoria.ULTIMA_RESPUESTA, respuesta);
    }

    private static boolean esEstadoFinal(Response respuesta) {
        if (respuesta.statusCode() != 200) {
            return true; // un error no se arregla esperando
        }
        String estado = Json.intentarLeer(respuesta.asString(), TransactionResponse.class)
                .map(TransactionResponse::data)
                .map(TransactionResponse.Data::status)
                .orElse(null);
        return estado != null && !"PENDING".equals(estado);
    }
}
