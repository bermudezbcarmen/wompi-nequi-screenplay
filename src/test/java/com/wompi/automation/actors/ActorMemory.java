package com.wompi.automation.actors;

import com.wompi.automation.models.TransactionRequest;
import io.restassured.response.Response;

/** Claves de lo que el actor recuerda durante un escenario. */
public final class ActorMemory {

    public static final MemoryKey<String> TOKEN_ACEPTACION = MemoryKey.of("tokenAceptacion", String.class);
    public static final MemoryKey<String> ID_TRANSACCION = MemoryKey.of("idTransaccion", String.class);
    public static final MemoryKey<Response> ULTIMA_RESPUESTA = MemoryKey.of("ultimaRespuesta", Response.class);
    public static final MemoryKey<TransactionRequest> ULTIMA_SOLICITUD =
            MemoryKey.of("ultimaSolicitud", TransactionRequest.class);

    private ActorMemory() {
    }
}
