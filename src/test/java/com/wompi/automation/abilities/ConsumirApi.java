package com.wompi.automation.abilities;

import io.restassured.RestAssured;
import io.restassured.http.ContentType;
import io.restassured.specification.RequestSpecification;

/**
 * Habilidad que permite al actor consumir la API de Wompi.
 * Solo configura REST Assured (URL base, formato JSON, autenticación Bearer);
 * las peticiones las envían las interacciones (EnviarGet, EnviarPost).
 */
public class ConsumirApi implements Ability {

    private final String urlBase;

    private ConsumirApi(String urlBase) {
        this.urlBase = urlBase.endsWith("/") ? urlBase.substring(0, urlBase.length() - 1) : urlBase;
    }

    public static ConsumirApi en(String urlBase) {
        return new ConsumirApi(urlBase);
    }

    public String urlDe(String ruta) {
        return urlBase + "/" + ruta;
    }

    /** @param llave llave Bearer; null para enviar la petición sin autenticación */
    public RequestSpecification solicitud(String llave) {
        RequestSpecification especificacion = RestAssured.given()
                .contentType(ContentType.JSON)
                .accept(ContentType.JSON);
        if (llave != null) {
            especificacion = especificacion.header("Authorization", "Bearer " + llave);
        }
        return especificacion;
    }
}
