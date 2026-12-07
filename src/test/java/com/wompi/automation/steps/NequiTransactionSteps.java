package com.wompi.automation.steps;

import com.wompi.automation.actors.Actor;
import com.wompi.automation.actors.Cast;
import com.wompi.automation.models.TransactionRequest;
import com.wompi.automation.models.TransactionResponse;
import com.wompi.automation.questions.ResponseCode;
import com.wompi.automation.questions.TransactionDetails;
import com.wompi.automation.questions.SubmittedRequest;
import com.wompi.automation.tasks.CreateNequiTransaction;
import com.wompi.automation.tasks.GetAcceptanceToken;
import com.wompi.automation.utils.ReferenceGenerator;
import io.cucumber.java.es.Cuando;
import io.cucumber.java.es.Entonces;

import static org.assertj.core.api.Assertions.assertThat;

public class NequiTransactionSteps {

    @Cuando("el comercio crea una transacción Nequi con el número que aprueba")
    public void creaTransaccionAprobada() {
        Cast.actual().intenta(CreateNequiTransaction.conLosDatos("aprobada"));
    }

    @Cuando("el comercio crea una transacción Nequi con el número que rechaza")
    public void creaTransaccionRechazada() {
        Cast.actual().intenta(CreateNequiTransaction.conLosDatos("rechazada"));
    }

    @Cuando("el comercio crea una transacción Nequi con los datos {string}")
    public void creaTransaccionConLosDatos(String dataset) {
        Cast.actual().intenta(CreateNequiTransaction.conLosDatos(dataset));
    }

    @Cuando("el comercio crea dos transacciones Nequi con la misma referencia")
    public void creaDosTransaccionesConLaMismaReferencia() {
        String referencia = ReferenceGenerator.nueva();
        Actor actor = Cast.actual();
        actor.intenta(CreateNequiTransaction.conLosDatos("aprobada").conReferencia(referencia));
        assertThat(actor.pregunta(ResponseCode.ultimo()))
                .as("La primera creación con la referencia " + referencia + " debe ser aceptada")
                .isIn(200, 201);
        actor.intenta(GetAcceptanceToken.conLaLlavePublica());
        assertThat(actor.pregunta(ResponseCode.ultimo()))
                .as("Código HTTP al renovar el token de aceptación").isEqualTo(200);
        actor.intenta(CreateNequiTransaction.conLosDatos("aprobada").conReferencia(referencia));
    }

    @Entonces("los datos de la transacción coinciden con la solicitud")
    public void losDatosCoincidenConLaSolicitud() {
        Actor actor = Cast.actual();
        TransactionRequest solicitud = actor.pregunta(SubmittedRequest.ultima());
        TransactionResponse.Data datos = actor.pregunta(TransactionDetails.ultimos());

        assertThat(datos).as("Datos de la transacción en la respuesta").isNotNull();
        assertThat(datos.id()).as("Id de la transacción").isNotBlank();
        assertThat(datos.reference()).as("Referencia").isEqualTo(solicitud.reference());
        assertThat(datos.amountInCents()).as("Monto en centavos").isEqualTo(solicitud.amountInCents().longValue());
        assertThat(datos.currency()).as("Moneda").isEqualTo(solicitud.currency());
    }
}
