package com.wompi.automation.questions;

import com.wompi.automation.actors.Actor;
import com.wompi.automation.actors.Memoria;
import com.wompi.automation.actors.Question;

/** Token de aceptación que el actor guardó. */
public class TokenDeAceptacion implements Question<String> {

    public static TokenDeAceptacion guardado() {
        return new TokenDeAceptacion();
    }

    @Override
    public String respondidaPor(Actor actor) {
        return actor.recordado(Memoria.TOKEN_ACEPTACION, String.class);
    }
}
