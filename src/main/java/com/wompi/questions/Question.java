package com.wompi.questions;

import com.wompi.actors.Actor;

@FunctionalInterface
public interface Question<T> {
    T answeredBy(Actor actor);
}
