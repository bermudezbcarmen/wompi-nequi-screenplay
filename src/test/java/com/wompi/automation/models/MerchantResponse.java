package com.wompi.automation.models;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonProperty;

@JsonIgnoreProperties(ignoreUnknown = true)
public record MerchantResponse(@JsonProperty("data") Data data) {

    @JsonIgnoreProperties(ignoreUnknown = true)
    public record Data(@JsonProperty("presigned_acceptance") PresignedAcceptance presignedAcceptance) {
    }

    @JsonIgnoreProperties(ignoreUnknown = true)
    public record PresignedAcceptance(@JsonProperty("acceptance_token") String acceptanceToken) {
    }

    /** Devuelve el token de aceptación o null si la respuesta no lo trae. */
    public String tokenDeAceptacion() {
        if (data == null || data.presignedAcceptance() == null) {
            return null;
        }
        return data.presignedAcceptance().acceptanceToken();
    }
}
