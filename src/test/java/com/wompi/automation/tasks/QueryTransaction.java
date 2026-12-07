package com.wompi.automation.tasks;

import com.wompi.automation.actors.Actor;
import com.wompi.automation.actors.ActorMemory;
import com.wompi.automation.actors.Task;
import com.wompi.automation.config.EnvConfig;
import com.wompi.automation.interactions.GetRequest;
import com.wompi.automation.interactions.Interaction;
import com.wompi.automation.models.TransactionResponse;
import com.wompi.automation.utils.Json;
import com.wompi.automation.utils.Polling;
import io.restassured.response.Response;

import java.time.Duration;

/** Consulta una transacción por id; opcionalmente espera (polling) hasta un estado final. */
public class QueryTransaction implements Task {

    private static final String ESTADO_PENDIENTE = "PENDING";

    private final String id;
    private boolean hastaEstadoFinal;

    private QueryTransaction(String id) {
        this.id = id;
    }

    /** Consulta la última transacción creada por el actor. */
    public static QueryTransaction creada() {
        return new QueryTransaction(null);
    }

    public static QueryTransaction conId(String id) {
        return new QueryTransaction(id);
    }

    public QueryTransaction hastaEstadoFinal() {
        this.hastaEstadoFinal = true;
        return this;
    }

    @Override
    public void ejecutarComo(Actor actor) {
        String idFinal = id != null ? id : actor.recordado(ActorMemory.ID_TRANSACCION);
        if (idFinal == null) {
            throw new IllegalStateException("No hay un id de transacción: la creación no devolvió un id.");
        }

        // Se usa la llave pública; si la API exige otra llave para esta consulta, ajustar aquí.
        String llavePublica = EnvConfig.requerir("WOMPI_PUBLIC_KEY");
        Interaction consulta = GetRequest.a("transactions/" + idFinal).conLlave(llavePublica);

        if (!hastaEstadoFinal) {
            actor.intenta(consulta);
            return;
        }

        Duration limite = segundos("POLL_TIMEOUT_SECONDS", 60);
        Duration intervalo = segundos("POLL_INTERVAL_SECONDS", 3);
        Polling.Resultado<Response> resultado = Polling.esperarHasta(
                () -> consultar(actor, consulta), QueryTransaction::esEstadoFinal, limite, intervalo);

        if (!resultado.condicionCumplida()) {
            // Un timeout es un fallo de la prueba con causa clara, no un "estado PENDING" confuso en el assert.
            throw new AssertionError("La transacción " + idFinal + " no llegó a un estado final en "
                    + limite.toSeconds() + " s (" + resultado.intentos() + " consultas). Último estado: "
                    + estadoDe(resultado.valor()));
        }
    }

    private static Duration segundos(String variable, int porDefecto) {
        int valor = EnvConfig.obtenerEntero(variable, porDefecto);
        if (valor <= 0) {
            throw new IllegalStateException("La variable " + variable + " debe ser mayor que cero");
        }
        return Duration.ofSeconds(valor);
    }

    /** Ejecuta la consulta y devuelve la respuesta que la interacción dejó en la memoria del actor. */
    private static Response consultar(Actor actor, Interaction consulta) {
        actor.intenta(consulta);
        return actor.recordadoObligatorio(ActorMemory.ULTIMA_RESPUESTA);
    }

    private static boolean esEstadoFinal(Response respuesta) {
        if (respuesta.statusCode() != 200) {
            return true; // un error no se arregla esperando
        }
        String estado = estadoDe(respuesta);
        return estado != null && !ESTADO_PENDIENTE.equals(estado);
    }

    private static String estadoDe(Response respuesta) {
        return Json.intentarLeer(respuesta.asString(), TransactionResponse.class)
                .map(TransactionResponse::data)
                .map(TransactionResponse.Data::status)
                .orElse(null);
    }
}
