package com.wompi.automation.utils;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.DeserializationFeature;
import com.fasterxml.jackson.databind.ObjectMapper;

import java.util.Optional;

public final class Json {

    private static final ObjectMapper MAPPER = new ObjectMapper()
            .configure(DeserializationFeature.FAIL_ON_UNKNOWN_PROPERTIES, false);

    private Json() {
    }

    public static String aTexto(Object objeto) {
        try {
            return MAPPER.writeValueAsString(objeto);
        } catch (JsonProcessingException e) {
            throw new IllegalStateException("No se pudo serializar el objeto a JSON", e);
        }
    }

    public static <T> T leer(String json, Class<T> tipo) {
        try {
            return MAPPER.readValue(json, tipo);
        } catch (JsonProcessingException e) {
            throw new IllegalStateException("No se pudo leer la respuesta JSON: " + json, e);
        }
    }

    public static <T> Optional<T> intentarLeer(String json, Class<T> tipo) {
        try {
            return Optional.ofNullable(MAPPER.readValue(json, tipo));
        } catch (Exception e) {
            return Optional.empty();
        }
    }
}
