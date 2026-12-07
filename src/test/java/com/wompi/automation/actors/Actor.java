package com.wompi.automation.actors;

import com.wompi.automation.abilities.Ability;

import java.util.HashMap;
import java.util.Map;

/** Quien actúa en la prueba: tiene habilidades, recuerda datos y ejecuta tareas. */
public class Actor {

    private final String nombre;
    private final Map<Class<? extends Ability>, Ability> habilidades = new HashMap<>();
    private final Map<MemoryKey<?>, Object> memoria = new HashMap<>();

    private Actor(String nombre) {
        this.nombre = nombre;
    }

    public static Actor llamado(String nombre) {
        return new Actor(nombre);
    }

    public Actor puede(Ability habilidad) {
        habilidades.put(habilidad.getClass(), habilidad);
        return this;
    }

    public <T extends Ability> T habilidad(Class<T> tipo) {
        Ability habilidad = habilidades.get(tipo);
        if (habilidad == null) {
            throw new IllegalStateException(nombre + " no tiene la habilidad " + tipo.getSimpleName());
        }
        return tipo.cast(habilidad);
    }

    public <T> void recordar(MemoryKey<T> clave, T valor) {
        memoria.put(clave, valor);
    }

    /** Devuelve lo recordado o null si el actor aún no lo ha guardado. */
    public <T> T recordado(MemoryKey<T> clave) {
        return clave.tipo().cast(memoria.get(clave));
    }

    /** Como {@link #recordado}, pero falla con un mensaje claro si el actor no recuerda el valor. */
    public <T> T recordadoObligatorio(MemoryKey<T> clave) {
        T valor = recordado(clave);
        if (valor == null) {
            throw new IllegalStateException(nombre + " aún no recuerda \"" + clave.nombre()
                    + "\". Revisa que el paso que lo guarda se haya ejecutado antes.");
        }
        return valor;
    }

    public void intenta(Task... tareas) {
        for (Task tarea : tareas) {
            tarea.ejecutarComo(this);
        }
    }

    public <T> T pregunta(Question<T> pregunta) {
        return pregunta.respondidaPor(this);
    }

    public String nombre() {
        return nombre;
    }
}
