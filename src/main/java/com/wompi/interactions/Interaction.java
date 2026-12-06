package com.wompi.interactions;

import com.wompi.actors.Actor;

@FunctionalInterface
public interface Interaction {
    void performAs(Actor actor);
}
