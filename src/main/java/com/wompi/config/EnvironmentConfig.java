package com.wompi.config;

import io.github.cdimascio.dotenv.Dotenv;

import java.net.URI;
import java.util.Optional;

public record EnvironmentConfig(
        String baseUrl,
        String publicKey,
        String privateKey,
        String integrityKey,
        String eventsKey,
        String customerEmail,
        int amountInCents,
        String currency,
        int connectTimeoutMillis,
        int readTimeoutMillis,
        boolean debugLogging) {

    private static final String DEFAULT_BASE_URL = "https://api-sandbox.co.uat.wompi.dev/v1";

    public static EnvironmentConfig fromEnvironment() {
        Dotenv dotenv = Dotenv.configure().ignoreIfMissing().load();

        String baseUrl = value("WOMPI_BASE_URL", dotenv).orElse(DEFAULT_BASE_URL);
        if (!baseUrl.endsWith("/")) {
            URI.create(baseUrl);
        } else {
            throw new IllegalArgumentException("WOMPI_BASE_URL must not end with a slash");
        }

        return new EnvironmentConfig(
                baseUrl,
                value("WOMPI_PUBLIC_KEY", dotenv).orElse(""),
                value("WOMPI_PRIVATE_KEY", dotenv).orElse(""),
                value("WOMPI_INTEGRITY_KEY", dotenv).orElse(""),
                value("WOMPI_EVENTS_KEY", dotenv).orElse(""),
                value("WOMPI_CUSTOMER_EMAIL", dotenv).orElse("qa@example.com"),
                positiveInteger("WOMPI_AMOUNT_IN_CENTS", dotenv, 10000),
                value("WOMPI_CURRENCY", dotenv).orElse("COP"),
                positiveInteger("WOMPI_CONNECT_TIMEOUT_MS", dotenv, 10000),
                positiveInteger("WOMPI_READ_TIMEOUT_MS", dotenv, 30000),
                Boolean.parseBoolean(value("WOMPI_DEBUG_LOGGING", dotenv).orElse("false")));
    }

    private static Optional<String> value(String name, Dotenv dotenv) {
        String systemValue = System.getenv(name);
        if (systemValue != null && !systemValue.isBlank()) {
            return Optional.of(systemValue.trim());
        }
        try {
            String fileValue = dotenv.get(name);
            if (fileValue != null && !fileValue.isBlank()) {
                return Optional.of(fileValue.trim());
            }
        } catch (RuntimeException ignored) {
            // Missing optional .env files are intentionally allowed.
        }
        return Optional.empty();
    }

    private static int positiveInteger(String name, Dotenv dotenv, int defaultValue) {
        String value = value(name, dotenv).orElse(String.valueOf(defaultValue));
        try {
            int parsed = Integer.parseInt(value);
            if (parsed <= 0) {
                throw new IllegalArgumentException(name + " must be positive");
            }
            return parsed;
        } catch (NumberFormatException exception) {
            throw new IllegalArgumentException(name + " must be an integer", exception);
        }
    }
}
