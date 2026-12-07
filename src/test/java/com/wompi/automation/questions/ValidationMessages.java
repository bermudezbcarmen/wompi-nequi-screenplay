package com.wompi.automation.questions;

import com.wompi.automation.actors.Actor;
import com.wompi.automation.actors.Question;

import java.util.List;

/** Mensajes de validación que la API devolvió para un campo (error.messages.&lt;campo&gt;). */
public class ValidationMessages implements Question<List<String>> {

    private final String campo;

    private ValidationMessages(String campo) {
        this.campo = campo;
    }

    public static ValidationMessages de(String campo) {
        return new ValidationMessages(campo);
    }

    @Override
    public List<String> respondidaPor(Actor actor) {
        return LastResponse.lista(LastResponse.de(actor), "error.messages." + campo);
    }
}
