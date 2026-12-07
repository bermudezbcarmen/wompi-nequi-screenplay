package com.wompi.automation.utils;

import java.time.Duration;
import java.util.function.Predicate;
import java.util.function.Supplier;

/** Espera activa con tiempo máximo; evita pausas fijas que hacen las pruebas lentas e inestables. */
public final class Polling {

    private Polling() {
    }

    /**
     * @param valor           último valor obtenido
     * @param condicionCumplida si el último valor cumplió la condición antes del límite
     * @param intentos        cuántas veces se consultó la fuente
     */
    public record Resultado<T>(T valor, boolean condicionCumplida, int intentos, Duration transcurrido) {
    }

    public static <T> Resultado<T> esperarHasta(Supplier<T> fuente, Predicate<T> condicion,
                                                Duration limite, Duration intervalo) {
        if (intervalo.isZero() || intervalo.isNegative()) {
            throw new IllegalArgumentException("El intervalo del polling debe ser mayor que cero");
        }
        long inicio = System.nanoTime();
        long fin = inicio + limite.toNanos();
        int intentos = 1;
        T valor = fuente.get();
        while (!condicion.test(valor) && System.nanoTime() < fin) {
            dormir(intervalo);
            valor = fuente.get();
            intentos++;
        }
        return new Resultado<>(valor, condicion.test(valor), intentos, Duration.ofNanos(System.nanoTime() - inicio));
    }

    private static void dormir(Duration intervalo) {
        try {
            Thread.sleep(intervalo.toMillis());
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            throw new IllegalStateException("La espera fue interrumpida", e);
        }
    }
}
