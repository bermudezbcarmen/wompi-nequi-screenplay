package com.wompi.automation.actors;

import java.util.Objects;

/**
 * Clave tipada de la memoria del actor. El tipo viaja con la clave, así guardar o leer
 * un valor con el tipo equivocado no compila (antes eran Strings y casts en cada lectura).
 */
public record MemoryKey<T>(String nombre, Class<T> tipo) {

    public MemoryKey {
        Objects.requireNonNull(nombre, "nombre");
        Objects.requireNonNull(tipo, "tipo");
    }

    public static <T> MemoryKey<T> of(String nombre, Class<T> tipo) {
        return new MemoryKey<>(nombre, tipo);
    }
}
