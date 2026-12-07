package com.wompi.automation.questions;

import com.wompi.automation.actors.Actor;
import com.wompi.automation.actors.ActorMemory;
import com.wompi.automation.actors.Question;
import com.wompi.automation.models.TransactionRequest;

/** Última solicitud de transacción que envió el actor. */
public class SubmittedRequest implements Question<TransactionRequest> {

    public static SubmittedRequest ultima() {
        return new SubmittedRequest();
    }

    @Override
    public TransactionRequest respondidaPor(Actor actor) {
        return actor.recordado(ActorMemory.ULTIMA_SOLICITUD, TransactionRequest.class);
    }
}
