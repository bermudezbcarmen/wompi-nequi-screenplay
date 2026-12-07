package com.wompi.automation.actors;

import com.wompi.automation.abilities.Ability;

import java.util.HashMap;
import java.util.Map;

/** Quien actúa en la prueba: tiene habilidades, recuerda datos y ejecuta tareas. */
public class Actor {

    private final String nombre;
    private final Map<Class<? extends Ability>, Ability> habilidades = new HashMap<>();
    private final Map<String, Object> memoria = new HashMap<>();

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

    public void recordar(String clave, Object valor) {
        memoria.put(clave, valor);
    }

    public <T> T recordado(String clave, Class<T> tipo) {
        Object valor = memoria.get(clave);
        return valor == null ? null : tipo.cast(valor);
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
