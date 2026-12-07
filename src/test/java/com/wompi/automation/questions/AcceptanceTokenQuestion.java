package com.wompi.automation.questions;

import com.wompi.automation.actors.Actor;
import com.wompi.automation.actors.ActorMemory;
import com.wompi.automation.actors.Question;

/** Token de aceptación que el actor guardó (null si aún no lo tiene). */
public class AcceptanceTokenQuestion implements Question<String> {

    public static AcceptanceTokenQuestion guardado() {
        return new AcceptanceTokenQuestion();
    }

    @Override
    public String respondidaPor(Actor actor) {
        return actor.recordado(ActorMemory.TOKEN_ACEPTACION);
    }
}
