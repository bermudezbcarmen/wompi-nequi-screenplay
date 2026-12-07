package com.wompi.automation.questions;

import com.wompi.automation.actors.Actor;
import com.wompi.automation.actors.Question;

/** Código HTTP de la última respuesta. */
public class ResponseCode implements Question<Integer> {

    public static ResponseCode ultimo() {
        return new ResponseCode();
    }

    @Override
    public Integer respondidaPor(Actor actor) {
        return LastResponse.de(actor).statusCode();
    }
}
