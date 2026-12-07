package com.wompi.automation.testdata;

import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;

import java.io.IOException;
import java.io.InputStream;
import java.util.Map;

/** Carga los datasets de src/test/resources/testdata. Un error de tipeo en el JSON falla de inmediato. */
public final class DatosDePrueba {

    private static final String RECURSO_NEQUI = "/testdata/nequi_transacciones.json";
    private static final Map<String, TransaccionData> NEQUI = cargar(RECURSO_NEQUI);

    private DatosDePrueba() {
    }

    public static TransaccionData nequi(String nombre) {
        TransaccionData base = NEQUI.get("base");
        if (base == null) {
            throw new IllegalStateException("El dataset " + RECURSO_NEQUI + " debe tener una entrada \"base\".");
        }
        TransaccionData dataset = NEQUI.get(nombre);
        if (dataset == null) {
            throw new IllegalArgumentException("No existe el dataset \"" + nombre + "\". Disponibles: " + NEQUI.keySet());
        }
        return dataset.sobre(base);
    }

    private static Map<String, TransaccionData> cargar(String recurso) {
        try (InputStream entrada = DatosDePrueba.class.getResourceAsStream(recurso)) {
            if (entrada == null) {
                throw new IllegalStateException("No se encontró el dataset " + recurso);
            }
            // ObjectMapper estricto: propiedades desconocidas generan error (detecta errores de tipeo)
            return new ObjectMapper().readValue(entrada, new TypeReference<Map<String, TransaccionData>>() {
            });
        } catch (IOException e) {
            throw new IllegalStateException("No se pudo leer el dataset " + recurso, e);
        }
    }
}
