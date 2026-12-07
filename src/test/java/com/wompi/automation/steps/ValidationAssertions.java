package com.wompi.automation.steps;

import com.wompi.automation.actors.Actor;
import com.wompi.automation.actors.Cast;
import com.wompi.automation.questions.ErrorType;
import com.wompi.automation.questions.ValidationMessages;

import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;

/** Verificaciones de errores de validación que comparten varios steps. Solo hablan con el actor, nunca con REST Assured. */
final class ValidationAssertions {

    static final String TIPO_ERROR_VALIDACION = "INPUT_VALIDATION_ERROR";

    private ValidationAssertions() {
    }

    static void errorDeValidacion(String campo, List<String> mensajesEsperados) {
        Actor actor = Cast.actual();
        assertThat(actor.pregunta(ErrorType.devuelto()))
                .as("Tipo de error").isEqualTo(TIPO_ERROR_VALIDACION);
        assertThat(actor.pregunta(ValidationMessages.de(campo)))
                .as("Mensajes de validación para " + campo)
                .containsExactlyElementsOf(mensajesEsperados);
    }
}
