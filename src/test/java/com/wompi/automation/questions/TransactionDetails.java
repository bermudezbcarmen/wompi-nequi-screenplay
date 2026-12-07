package com.wompi.automation.questions;

import com.wompi.automation.actors.Actor;
import com.wompi.automation.actors.Question;
import com.wompi.automation.models.TransactionResponse;
import com.wompi.automation.utils.Json;

/** Datos de la transacción devueltos en la última respuesta (null si la respuesta no los trae). */
public class TransactionDetails implements Question<TransactionResponse.Data> {

    public static TransactionDetails ultimos() {
        return new TransactionDetails();
    }

    @Override
    public TransactionResponse.Data respondidaPor(Actor actor) {
        return Json.intentarLeer(LastResponse.de(actor).asString(), TransactionResponse.class)
                .map(TransactionResponse::data)
                .orElse(null);
    }
}
