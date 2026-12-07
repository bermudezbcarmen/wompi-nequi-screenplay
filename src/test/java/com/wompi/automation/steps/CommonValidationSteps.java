package com.wompi.automation.steps;

import com.wompi.automation.actors.Actor;
import com.wompi.automation.actors.Cast;
import com.wompi.automation.questions.ErrorReason;
import com.wompi.automation.questions.ErrorType;
import com.wompi.automation.questions.ResponseCode;
import io.cucumber.datatable.DataTable;
import io.cucumber.java.es.Entonces;

import java.util.Arrays;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;

public class CommonValidationSteps {

    private static final String SEPARADOR_MENSAJES = ";";

    @Entonces("la API responde con código {int}")
    public void laApiRespondeConCodigo(int codigo) {
        assertThat(Cast.actual().pregunta(ResponseCode.ultimo()))
                .as("Código HTTP de la respuesta").isEqualTo(codigo);
    }

    @Entonces("la respuesta contiene el error de tipo {string} y la razón {string}")
    public void laRespuestaContieneElErrorDeTipoYLaRazon(String tipoEsperado, String razonEsperada) {
        Actor actor = Cast.actual();
        assertThat(actor.pregunta(ErrorType.devuelto())).as("Tipo de error").isEqualTo(tipoEsperado);
        assertThat(actor.pregunta(ErrorReason.devuelta())).as("Razón del error").isEqualTo(razonEsperada);
    }

    @Entonces("la respuesta contiene el error de validación en {string}:")
    public void laRespuestaContieneErrorDeValidacion(String campo, DataTable mensajesEsperados) {
        ValidationAssertions.errorDeValidacion(campo, mensajesEsperados.asList().stream()
                .filter(mensaje -> mensaje != null && !mensaje.isBlank())
                .toList());
    }

    /** Variante para Esquemas del escenario: los mensajes van en una sola celda, separados por ";". */
    @Entonces("la respuesta contiene el error de validación en {string} con los mensajes {string}")
    public void laRespuestaContieneErrorDeValidacionConMensajes(String campo, String mensajes) {
        List<String> esperados = Arrays.stream(mensajes.split(SEPARADOR_MENSAJES))
                .map(String::trim)
                .filter(mensaje -> !mensaje.isEmpty())
                .toList();
        ValidationAssertions.errorDeValidacion(campo, esperados);
    }

    @Entonces("la respuesta indica que la firma es inválida")
    public void laRespuestaIndicaFirmaInvalida() {
        ValidationAssertions.errorDeValidacion("signature", List.of("La firma es inválida"));
    }
}
