package com.wompi.automation.steps;

import com.wompi.automation.actors.Cast;
import com.wompi.automation.questions.TransactionStatus;
import com.wompi.automation.tasks.QueryTransaction;
import io.cucumber.java.es.Cuando;
import io.cucumber.java.es.Entonces;

import static org.assertj.core.api.Assertions.assertThat;

public class TransactionQuerySteps {

    @Cuando("el comercio consulta la transacción creada")
    public void consultaLaTransaccionCreada() {
        Cast.actual().intenta(QueryTransaction.creada());
    }

    @Cuando("el comercio consulta la transacción hasta que tenga un estado final")
    public void consultaHastaEstadoFinal() {
        Cast.actual().intenta(QueryTransaction.creada().hastaEstadoFinal());
    }

    @Cuando("el comercio consulta la transacción con el id {string}")
    public void consultaConId(String id) {
        Cast.actual().intenta(QueryTransaction.conId(id));
    }

    @Entonces("la transacción queda en estado {string}")
    public void laTransaccionQuedaEnEstado(String estadoEsperado) {
        assertThat(Cast.actual().pregunta(TransactionStatus.actual()))
                .as("Estado de la transacción").isEqualTo(estadoEsperado);
    }
}
