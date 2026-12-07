package com.wompi.automation.models;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonProperty;
import com.fasterxml.jackson.databind.JsonNode;

/** Respuesta de error de la API. El detalle se deja como JsonNode porque su forma varía según el error. */
@JsonIgnoreProperties(ignoreUnknown = true)
public record ErrorResponse(@JsonProperty("error") JsonNode error) {

    public boolean tieneDetalle() {
        if (error == null || error.isNull() || error.isMissingNode()) {
            return false;
        }
        return error.isContainerNode() ? error.size() > 0 : !error.asText().isBlank();
    }
}
