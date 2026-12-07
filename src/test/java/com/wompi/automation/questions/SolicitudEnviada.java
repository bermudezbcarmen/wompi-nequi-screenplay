package com.wompi.automation.questions;

import com.wompi.automation.actors.Actor;
import com.wompi.automation.actors.Memoria;
import com.wompi.automation.actors.Question;
import com.wompi.automation.models.TransactionRequest;

/** Última solicitud de transacción que envió el actor. */
public class SolicitudEnviada implements Question<TransactionRequest> {

    public static SolicitudEnviada ultima() {
        return new SolicitudEnviada();
    }

    @Override
    public TransactionRequest respondidaPor(Actor actor) {
        return actor.recordado(Memoria.ULTIMA_SOLICITUD, TransactionRequest.class);
    }
}
