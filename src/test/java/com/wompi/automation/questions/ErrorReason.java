package com.wompi.automation.questions;

import com.wompi.automation.actors.Actor;
import com.wompi.automation.actors.Question;

/** Razón del error (error.reason) de la última respuesta. */
public class ErrorReason implements Question<String> {

    public static ErrorReason devuelta() {
        return new ErrorReason();
    }

    @Override
    public String respondidaPor(Actor actor) {
        return LastResponse.texto(LastResponse.de(actor), "error.reason");
    }
}
