package com.wompi.abilities;

import com.wompi.config.EnvironmentConfig;
import io.restassured.RestAssured;
import io.restassured.config.HttpClientConfig;
import io.restassured.config.RestAssuredConfig;
import io.restassured.specification.RequestSpecification;

public record CallAnApi(EnvironmentConfig config) {

    public RequestSpecification request() {
        RestAssuredConfig restConfig = RestAssuredConfig.config()
                .httpClient(HttpClientConfig.httpClientConfig()
                        .setParam("http.connection.timeout", config.connectTimeoutMillis())
                        .setParam("http.socket.timeout", config.readTimeoutMillis()));

        return RestAssured.given()
                .baseUri(config.baseUrl())
                .config(restConfig)
                .accept("application/json");
    }
}
