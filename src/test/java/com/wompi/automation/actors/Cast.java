package com.wompi.automation.actors;

import com.wompi.automation.abilities.Ability;

/** Entrega el actor del escenario en curso (uno por escenario, así las pruebas no comparten estado). */
public final class Cast {

    private static final ThreadLocal<Actor> ACTUAL = new ThreadLocal<>();

    private Cast() {
    }

    public static Actor iniciar(String nombre, Ability... habilidades) {
        Actor actor = Actor.llamado(nombre);
        for (Ability habilidad : habilidades) {
            actor.puede(habilidad);
        }
        ACTUAL.set(actor);
        return actor;
    }

    public static Actor actual() {
        Actor actor = ACTUAL.get();
        if (actor == null) {
            throw new IllegalStateException("No hay un actor activo. Revisa que el hook @Before se ejecute.");
        }
        return actor;
    }

    public static void limpiar() {
        ACTUAL.remove();
    }
}
