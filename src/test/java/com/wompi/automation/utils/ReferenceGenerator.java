package com.wompi.automation.utils;

import java.util.concurrent.ThreadLocalRandom;

/** Genera referencias únicas por ejecución (la referencia de una transacción debe ser única). */
public final class ReferenceGenerator {

    private ReferenceGenerator() {
    }

    public static String nueva() {
        return "REF-" + System.currentTimeMillis() + "-" + ThreadLocalRandom.current().nextInt(100, 1000);
    }
}
