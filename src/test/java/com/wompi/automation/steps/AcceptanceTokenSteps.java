package com.wompi.automation.steps;

import com.wompi.automation.actors.Actor;
import com.wompi.automation.actors.ActorMemory;
import com.wompi.automation.actors.Cast;
import com.wompi.automation.questions.AcceptanceTokenQuestion;
import com.wompi.automation.questions.ResponseCode;
import com.wompi.automation.tasks.CreateNequiTransaction;
import com.wompi.automation.tasks.GetAcceptanceToken;
import io.cucumber.java.es.Cuando;
import io.cucumber.java.es.Dado;
import io.cucumber.java.es.Entonces;

import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;

public class AcceptanceTokenSteps {

    @Dado("que el comercio obtiene el token de aceptación")
    public void elComercioObtieneElTokenDeAceptacion() {
        Actor actor = Cast.actual();
        actor.intenta(GetAcceptanceToken.conLaLlavePublica());

        assertThat(actor.pregunta(ResponseCode.ultimo()))
                .as("Código HTTP al obtener el token de aceptación").isEqualTo(200);
        assertThat(actor.pregunta(AcceptanceTokenQuestion.guardado()))
                .as("Token de aceptación").isNotBlank();
    }

    @Cuando("el comercio crea una transacción Nequi con el token de aceptación que ya fue usado")
    public void creaTransaccionConTokenUsado() {
        Actor actor = Cast.actual();
        String tokenUsado = actor.recordadoObligatorio(ActorMemory.TOKEN_ACEPTACION);
        actor.intenta(CreateNequiTransaction.conLosDatos("aprobada").conTokenDeAceptacion(tokenUsado));
    }

    @Entonces("la respuesta indica que el token de aceptación ya fue usado")
    public void laRespuestaIndicaTokenDeAceptacionUsado() {
        ValidationAssertions.errorDeValidacion("acceptance_token", List.of("El token de aceptación ya fue usado"));
    }

    @Entonces("la respuesta indica que falta el token de aceptación")
    public void laRespuestaIndicaTokenDeAceptacionAusente() {
        ValidationAssertions.errorDeValidacion("acceptance_token", List.of("No está presente"));
    }
}
