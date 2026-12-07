package com.wompi.automation.abilities;

import com.wompi.automation.config.EnvConfig;
import io.restassured.RestAssured;
import io.restassured.config.HttpClientConfig;
import io.restassured.config.LogConfig;
import io.restassured.config.RestAssuredConfig;
import io.restassured.http.ContentType;
import io.restassured.specification.RequestSpecification;

/**
 * Habilidad que permite al actor consumir la API de Wompi.
 * Solo configura REST Assured (URL base, formato JSON, autenticación Bearer, tiempos de espera
 * y log opcional); las peticiones las envían las interacciones (GetRequest, PostRequest).
 */
public class ApiClient implements Ability {

    private static final int TIMEOUT_CONEXION_MS = 10_000;
    private static final int TIMEOUT_LECTURA_MS = 30_000;

    private final String urlBase;
    private final RestAssuredConfig configuracion;
    private final boolean registrarPeticiones;

    private ApiClient(String urlBase) {
        this.urlBase = urlBase.endsWith("/") ? urlBase.substring(0, urlBase.length() - 1) : urlBase;
        // Sin tiempos de espera, un sandbox lento deja la ejecución colgada indefinidamente.
        this.configuracion = RestAssuredConfig.config()
                .httpClient(HttpClientConfig.httpClientConfig()
                        .setParam("http.connection.timeout", TIMEOUT_CONEXION_MS)
                        .setParam("http.socket.timeout", TIMEOUT_LECTURA_MS))
                // Si se activa el log, la llave Bearer nunca se imprime.
                .logConfig(LogConfig.logConfig().blacklistHeader("Authorization"));
        this.registrarPeticiones = "true".equalsIgnoreCase(EnvConfig.obtener("HTTP_LOG"));
    }

    public static ApiClient en(String urlBase) {
        return new ApiClient(urlBase);
    }

    public String urlDe(String ruta) {
        return urlBase + "/" + ruta;
    }

    /** @param llave llave Bearer; null para enviar la petición sin autenticación */
    public RequestSpecification solicitud(String llave) {
        RequestSpecification especificacion = RestAssured.given()
                .config(configuracion)
                .contentType(ContentType.JSON)
                .accept(ContentType.JSON);
        if (registrarPeticiones) {
            especificacion = especificacion.log().all();
        }
        if (llave != null) {
            especificacion = especificacion.header("Authorization", "Bearer " + llave);
        }
        return especificacion;
    }
}
