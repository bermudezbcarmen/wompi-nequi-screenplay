package com.wompi.automation.abilities;

import com.wompi.automation.utils.Json;
import io.restassured.RestAssured;
import io.restassured.http.ContentType;
import io.restassured.response.Response;
import io.restassured.specification.RequestSpecification;

/**
 * Habilidad que permite al actor consumir la API de Wompi.
 * Encapsula REST Assured: URL base, formato JSON y autenticación Bearer.
 */
public class ConsumirApi implements Ability {

    private final String urlBase;

    private ConsumirApi(String urlBase) {
        this.urlBase = urlBase.endsWith("/") ? urlBase.substring(0, urlBase.length() - 1) : urlBase;
    }

    public static ConsumirApi en(String urlBase) {
        return new ConsumirApi(urlBase);
    }

    /** @param llave llave Bearer; null para enviar la petición sin autenticación */
    public Response get(String ruta, String llave) {
        return solicitud(llave).when().get(urlBase + "/" + ruta);
    }

    /** @param llave llave Bearer; null para enviar la petición sin autenticación */
    public Response post(String ruta, Object cuerpo, String llave) {
        return solicitud(llave).body(Json.aTexto(cuerpo)).when().post(urlBase + "/" + ruta);
    }

    private RequestSpecification solicitud(String llave) {
        RequestSpecification especificacion = RestAssured.given()
                .contentType(ContentType.JSON)
                .accept(ContentType.JSON);
        if (llave != null) {
            especificacion = especificacion.header("Authorization", "Bearer " + llave);
        }
        return especificacion;
    }
}
