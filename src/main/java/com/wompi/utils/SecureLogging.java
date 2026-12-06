package com.wompi.utils;

import java.util.Locale;

public final class SecureLogging {

    private static final String REDACTED = "[REDACTED]";

    private SecureLogging() {
    }

    public static String redact(String text) {
        if (text == null || text.isBlank()) {
            return text;
        }
        String redacted = text
                .replaceAll("(?i)(authorization\\s*[:=]\\s*)[^,;\\s]+", "$1" + REDACTED)
                .replaceAll("(?i)((?:public|private|integrity|events)[_-]?key\\s*[:=]\\s*)[^,;\\s]+", "$1" + REDACTED)
                .replaceAll("(?i)(acceptance[_-]?token\\s*[:=]\\s*)[^,;}\\s]+", "$1" + REDACTED);
        return redacted;
    }

    public static boolean looksLikeSecret(String name) {
        String normalized = name.toLowerCase(Locale.ROOT);
        return normalized.contains("key")
                || normalized.contains("token")
                || normalized.contains("authorization")
                || normalized.contains("secret");
    }
}
