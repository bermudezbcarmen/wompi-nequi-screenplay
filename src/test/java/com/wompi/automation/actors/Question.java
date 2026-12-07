package com.wompi.automation.actors;

/** Algo que se le pregunta al actor sobre lo ocurrido (Screenplay). */
public interface Question<T> {
    T respondidaPor(Actor actor);
}
