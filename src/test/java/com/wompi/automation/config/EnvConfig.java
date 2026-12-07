package com.wompi.automation.config;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * Lee la configuración desde variables de entorno del sistema y, si no existen,
 * desde un archivo .env local (que nunca se versiona).
 */
public final class EnvConfig {

    private static final Map<String, String> ARCHIVO = cargarArchivoEnv();

    private EnvConfig() {
    }

    public static String obtener(String clave) {
        String valor = System.getenv(clave);
        if (valor == null || valor.isBlank()) {
            valor = ARCHIVO.get(clave);
        }
        return (valor == null || valor.isBlank()) ? null : valor.trim();
    }

    public static String requerir(String clave) {
        String valor = obtener(clave);
        if (valor == null) {
            throw new IllegalStateException("Falta la variable de entorno " + clave
                    + ". Defínela en el archivo .env (ver .env.example).");
        }
        return valor;
    }

    public static int obtenerEntero(String clave, int porDefecto) {
        String valor = obtener(clave);
        if (valor == null) {
            return porDefecto;
        }
        try {
            return Integer.parseInt(valor);
        } catch (NumberFormatException e) {
            throw new IllegalStateException("La variable " + clave + " debe ser un número entero", e);
        }
    }

    private static Map<String, String> cargarArchivoEnv() {
        Map<String, String> valores = new HashMap<>();
        Path ruta = Path.of(".env");
        if (!Files.exists(ruta)) {
            return valores;
        }
        try {
            List<String> lineas = Files.readAllLines(ruta, StandardCharsets.UTF_8);
            for (String linea : lineas) {
                String texto = linea.replace("\uFEFF", "").trim();
                if (texto.isEmpty() || texto.startsWith("#") || !texto.contains("=")) {
                    continue;
                }
                int indice = texto.indexOf('=');
                String clave = texto.substring(0, indice).trim();
                String valor = texto.substring(indice + 1).trim();
                if (valor.length() >= 2 && valor.startsWith("\"") && valor.endsWith("\"")) {
                    valor = valor.substring(1, valor.length() - 1);
                }
                valores.put(clave, valor);
            }
        } catch (IOException e) {
            throw new IllegalStateException("No se pudo leer el archivo .env", e);
        }
        return valores;
    }
}
