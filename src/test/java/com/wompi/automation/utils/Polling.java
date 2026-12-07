package com.wompi.automation.utils;

import java.time.Duration;
import java.util.function.Predicate;
import java.util.function.Supplier;

/** Espera activa con tiempo máximo; evita pausas fijas que hacen las pruebas lentas e inestables. */
public final class Polling {

    private Polling() {
    }

    /** Devuelve el último valor obtenido, se haya cumplido o no la condición antes del límite. */
    public static <T> T esperarHasta(Supplier<T> fuente, Predicate<T> condicion, Duration limite, Duration intervalo) {
        long fin = System.nanoTime() + limite.toNanos();
        T valor = fuente.get();
        while (!condicion.test(valor) && System.nanoTime() < fin) {
            try {
                Thread.sleep(intervalo.toMillis());
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
                throw new IllegalStateException("La espera fue interrumpida", e);
            }
            valor = fuente.get();
        }
        return valor;
    }
}
