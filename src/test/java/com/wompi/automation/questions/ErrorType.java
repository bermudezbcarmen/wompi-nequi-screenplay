package com.wompi.automation.questions;

import com.wompi.automation.actors.Actor;
import com.wompi.automation.actors.Question;

/** Tipo de error (error.type) de la última respuesta, por ejemplo INPUT_VALIDATION_ERROR. */
public class ErrorType implements Question<String> {

    public static ErrorType devuelto() {
        return new ErrorType();
    }

    @Override
    public String respondidaPor(Actor actor) {
        return LastResponse.texto(LastResponse.de(actor), "error.type");
    }
}
