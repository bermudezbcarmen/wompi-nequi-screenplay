package com.wompi.automation.steps;

import com.wompi.automation.actors.Cast;
import com.wompi.automation.actors.ActorMemory;
import com.wompi.automation.questions.ResponseCode;
import com.wompi.automation.questions.ErrorDetails;
import io.cucumber.datatable.DataTable;
import io.cucumber.java.es.Entonces;
import io.restassured.response.Response;

import static org.assertj.core.api.Assertions.assertThat;

public class CommonValidationSteps {

    @Entonces("la API responde con código {int}")
    public void laApiRespondeConCodigo(int codigo) {
        assertThat(Cast.actual().pregunta(ResponseCode.ultimo()))
                .as("Código HTTP de la respuesta").isEqualTo(codigo);
    }

    @Entonces("la API rechaza la solicitud con un código 4xx")
    public void laApiRechazaLaSolicitud() {
        assertThat(Cast.actual().pregunta(ResponseCode.ultimo()))
                .as("Código HTTP de la respuesta (se esperaba un error 4xx)")
                .isBetween(400, 499);
    }

    @Entonces("la respuesta incluye el detalle del error")
    public void laRespuestaIncluyeElDetalleDelError() {
        assertThat(Cast.actual().pregunta(ErrorDetails.presente()))
                .as("La respuesta debe incluir el detalle del error").isTrue();
    }

    @Entonces("la respuesta contiene el error de tipo {string} y la razón {string}")
    public void laRespuestaContieneElErrorDeTipoYLaRazon(String tipoEsperado, String razonEsperada) {
        Response respuesta = Cast.actual().recordado(ActorMemory.ULTIMA_RESPUESTA, Response.class);
        assertThat(respuesta).as("Última respuesta de la API").isNotNull();
        assertThat(respuesta.jsonPath().getString("error.type"))
                .as("Tipo de error").isEqualTo(tipoEsperado);
        assertThat(respuesta.jsonPath().getString("error.reason"))
                .as("Razón del error").isEqualTo(razonEsperada);
    }

    @Entonces("la respuesta contiene el error de validación en {string}:")
    public void laRespuestaContieneErrorDeValidacion(String campo, DataTable mensajesEsperados) {
        Response respuesta = Cast.actual().recordado(ActorMemory.ULTIMA_RESPUESTA, Response.class);
        assertThat(respuesta).as("Última respuesta de la API").isNotNull();
        assertThat(respuesta.jsonPath().getString("error.type"))
                .as("Tipo de error").isEqualTo("INPUT_VALIDATION_ERROR");
        assertThat(respuesta.jsonPath().getList("error.messages." + campo, String.class))
                .as("Mensajes de validación para " + campo)
                .containsExactlyElementsOf(mensajesEsperados.asList().stream()
                        .filter(mensaje -> mensaje != null && !mensaje.isBlank())
                        .toList());
    }

    @Entonces("la respuesta indica que la firma es inválida")
    public void laRespuestaIndicaFirmaInvalida() {
        Response respuesta = Cast.actual().recordado(ActorMemory.ULTIMA_RESPUESTA, Response.class);
        assertThat(respuesta).as("Última respuesta de la API").isNotNull();
        assertThat(respuesta.jsonPath().getString("error.type"))
                .as("Tipo de error").isEqualTo("INPUT_VALIDATION_ERROR");
        assertThat(respuesta.jsonPath().getList("error.messages.signature", String.class))
                .as("Detalle de la firma")
                .containsExactly("La firma es inválida");
    }
}
