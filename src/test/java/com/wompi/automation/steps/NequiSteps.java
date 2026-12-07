package com.wompi.automation.steps;

import com.wompi.automation.actors.Actor;
import com.wompi.automation.actors.Cast;
import com.wompi.automation.actors.Memoria;
import com.wompi.automation.models.TransactionRequest;
import com.wompi.automation.models.TransactionResponse;
import com.wompi.automation.questions.CodigoDeRespuesta;
import com.wompi.automation.questions.DatosDeLaTransaccion;
import com.wompi.automation.questions.DetalleDelError;
import com.wompi.automation.questions.EstadoDeLaTransaccion;
import com.wompi.automation.questions.SolicitudEnviada;
import com.wompi.automation.questions.TokenDeAceptacion;
import com.wompi.automation.tasks.ConsultarTransaccion;
import com.wompi.automation.tasks.CrearTransaccionNequi;
import com.wompi.automation.tasks.ObtenerTokenDeAceptacion;
import com.wompi.automation.utils.GeneradorReferencia;
import io.cucumber.datatable.DataTable;
import io.restassured.response.Response;
import io.cucumber.java.es.Cuando;
import io.cucumber.java.es.Dado;
import io.cucumber.java.es.Entonces;

import static org.assertj.core.api.Assertions.assertThat;

public class NequiSteps {

    // ---------- Dado ----------

    @Dado("que el comercio obtiene el token de aceptación")
    public void elComercioObtieneElTokenDeAceptacion() {
        Actor actor = Cast.actual();
        actor.intenta(ObtenerTokenDeAceptacion.conLaLlavePublica());

        assertThat(actor.pregunta(CodigoDeRespuesta.ultimo()))
                .as("Código HTTP al obtener el token de aceptación").isEqualTo(200);
        assertThat(actor.pregunta(TokenDeAceptacion.guardado()))
                .as("Token de aceptación").isNotBlank();
    }

    // ---------- Cuando: crear transacción ----------

    @Cuando("el comercio crea una transacción Nequi con el número que aprueba")
    public void creaTransaccionAprobada() {
        Cast.actual().intenta(CrearTransaccionNequi.conLosDatos("aprobada"));
    }

    @Cuando("el comercio crea una transacción Nequi con el número que rechaza")
    public void creaTransaccionRechazada() {
        Cast.actual().intenta(CrearTransaccionNequi.conLosDatos("rechazada"));
    }

    /** Los datos de entrada de cada caso están en src/test/resources/testdata/nequi_transacciones.json */
    @Cuando("el comercio crea una transacción Nequi con los datos {string}")
    public void creaTransaccionConLosDatos(String dataset) {
        Cast.actual().intenta(CrearTransaccionNequi.conLosDatos(dataset));
    }

    @Cuando("el comercio crea una transacción Nequi con el token de aceptación que ya fue usado")
    public void creaTransaccionConTokenUsado() {
        Actor actor = Cast.actual();
        String tokenUsado = actor.recordado(Memoria.TOKEN_ACEPTACION, String.class);
        actor.intenta(CrearTransaccionNequi.conLosDatos("aprobada").conTokenDeAceptacion(tokenUsado));
    }

    @Cuando("el comercio crea dos transacciones Nequi con la misma referencia")
    public void creaDosTransaccionesConLaMismaReferencia() {
        String referencia = GeneradorReferencia.nueva();
        Actor actor = Cast.actual();
        actor.intenta(CrearTransaccionNequi.conLosDatos("aprobada").conReferencia(referencia));
        assertThat(actor.pregunta(CodigoDeRespuesta.ultimo()))
                .as("La primera creación con la referencia " + referencia + " debe ser aceptada")
                .isIn(200, 201);
        actor.intenta(ObtenerTokenDeAceptacion.conLaLlavePublica());
        assertThat(actor.pregunta(CodigoDeRespuesta.ultimo()))
                .as("Código HTTP al renovar el token de aceptación").isEqualTo(200);
        assertThat(actor.pregunta(TokenDeAceptacion.guardado()))
                .as("Nuevo token de aceptación").isNotBlank();
        actor.intenta(CrearTransaccionNequi.conLosDatos("aprobada").conReferencia(referencia));
    }

    // ---------- Cuando: consultar transacción ----------

    @Cuando("el comercio consulta la transacción creada")
    public void consultaLaTransaccionCreada() {
        Cast.actual().intenta(ConsultarTransaccion.creada());
    }

    @Cuando("el comercio consulta la transacción hasta que tenga un estado final")
    public void consultaHastaEstadoFinal() {
        Cast.actual().intenta(ConsultarTransaccion.creada().hastaEstadoFinal());
    }

    @Cuando("el comercio consulta la transacción con el id {string}")
    public void consultaConId(String id) {
        Cast.actual().intenta(ConsultarTransaccion.conId(id));
    }

    // ---------- Entonces ----------

    @Entonces("la API responde con código {int}")
    public void laApiRespondeConCodigo(int codigo) {
        assertThat(Cast.actual().pregunta(CodigoDeRespuesta.ultimo()))
                .as("Código HTTP de la respuesta").isEqualTo(codigo);
    }

    @Entonces("la API rechaza la solicitud con un código 4xx")
    public void laApiRechazaLaSolicitud() {
        assertThat(Cast.actual().pregunta(CodigoDeRespuesta.ultimo()))
                .as("Código HTTP de la respuesta (se esperaba un error 4xx)")
                .isBetween(400, 499);
    }

    @Entonces("la respuesta incluye el detalle del error")
    public void laRespuestaIncluyeElDetalleDelError() {
        assertThat(Cast.actual().pregunta(DetalleDelError.presente()))
                .as("La respuesta debe incluir el detalle del error").isTrue();
    }

    @Entonces("la respuesta contiene el error de tipo {string} y la razón {string}")
    public void laRespuestaContieneElErrorDeTipoYLaRazon(String tipoEsperado, String razonEsperada) {
        Response respuesta = Cast.actual().recordado(Memoria.ULTIMA_RESPUESTA, Response.class);
        assertThat(respuesta).as("Última respuesta de la API").isNotNull();
        assertThat(respuesta.jsonPath().getString("error.type"))
                .as("Tipo de error").isEqualTo(tipoEsperado);
        assertThat(respuesta.jsonPath().getString("error.reason"))
                .as("Razón del error").isEqualTo(razonEsperada);
    }

    @Entonces("la respuesta contiene el error de validación en {string}:")
    public void laRespuestaContieneErrorDeValidacion(String campo, DataTable mensajesEsperados) {
        Response respuesta = Cast.actual().recordado(Memoria.ULTIMA_RESPUESTA, Response.class);
        assertThat(respuesta).as("Última respuesta de la API").isNotNull();
        assertThat(respuesta.jsonPath().getString("error.type"))
                .as("Tipo de error").isEqualTo("INPUT_VALIDATION_ERROR");
        assertThat(respuesta.jsonPath().getList("error.messages." + campo, String.class))
                .as("Mensajes de validación para " + campo)
                .containsExactlyElementsOf(mensajesEsperados.asList().stream()
                        .filter(mensaje -> mensaje != null && !mensaje.isBlank())
                        .toList());
    }

    @Entonces("la respuesta indica que el token de aceptación ya fue usado")
    public void laRespuestaIndicaTokenDeAceptacionUsado() {
        Response respuesta = Cast.actual().recordado(Memoria.ULTIMA_RESPUESTA, Response.class);
        assertThat(respuesta).as("Última respuesta de la API").isNotNull();
        assertThat(respuesta.jsonPath().getString("error.type"))
                .as("Tipo de error").isEqualTo("INPUT_VALIDATION_ERROR");
        assertThat(respuesta.jsonPath().getList("error.messages.acceptance_token", String.class))
                .as("Detalle del token de aceptación")
                .containsExactly("El token de aceptación ya fue usado");
    }

    @Entonces("la respuesta indica que falta el token de aceptación")
    public void laRespuestaIndicaTokenDeAceptacionAusente() {
        Response respuesta = Cast.actual().recordado(Memoria.ULTIMA_RESPUESTA, Response.class);
        assertThat(respuesta).as("Última respuesta de la API").isNotNull();
        assertThat(respuesta.jsonPath().getString("error.type"))
                .as("Tipo de error").isEqualTo("INPUT_VALIDATION_ERROR");
        assertThat(respuesta.jsonPath().getList("error.messages.acceptance_token", String.class))
                .as("Detalle del token de aceptación")
                .containsExactly("No está presente");
    }

    @Entonces("la respuesta indica que la firma es inválida")
    public void laRespuestaIndicaFirmaInvalida() {
        Response respuesta = Cast.actual().recordado(Memoria.ULTIMA_RESPUESTA, Response.class);
        assertThat(respuesta).as("Última respuesta de la API").isNotNull();
        assertThat(respuesta.jsonPath().getString("error.type"))
                .as("Tipo de error").isEqualTo("INPUT_VALIDATION_ERROR");
        assertThat(respuesta.jsonPath().getList("error.messages.signature", String.class))
                .as("Detalle de la firma")
                .containsExactly("La firma es inválida");
    }

    @Entonces("la transacción queda en estado {string}")
    public void laTransaccionQuedaEnEstado(String estadoEsperado) {
        assertThat(Cast.actual().pregunta(EstadoDeLaTransaccion.actual()))
                .as("Estado de la transacción").isEqualTo(estadoEsperado);
    }

    @Entonces("los datos de la transacción coinciden con la solicitud")
    public void losDatosCoincidenConLaSolicitud() {
        Actor actor = Cast.actual();
        TransactionRequest solicitud = actor.pregunta(SolicitudEnviada.ultima());
        TransactionResponse.Data datos = actor.pregunta(DatosDeLaTransaccion.ultimos());

        assertThat(datos).as("Datos de la transacción en la respuesta").isNotNull();
        assertThat(datos.id()).as("Id de la transacción").isNotBlank();
        assertThat(datos.reference()).as("Referencia").isEqualTo(solicitud.reference());
        assertThat(datos.amountInCents()).as("Monto en centavos").isEqualTo(solicitud.amountInCents().longValue());
        assertThat(datos.currency()).as("Moneda").isEqualTo(solicitud.currency());
    }
}
