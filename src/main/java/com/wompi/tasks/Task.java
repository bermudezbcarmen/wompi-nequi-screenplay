package com.wompi.tasks;

import com.wompi.actors.Actor;

@FunctionalInterface
public interface Task {
    void performAs(Actor actor);
}
