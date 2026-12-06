package com.wompi.questions;

import com.wompi.actors.Actor;

public record ConfiguredBaseUrl() implements Question<String> {

    @Override
    public String answeredBy(Actor actor) {
        return actor.api().config().baseUrl();
    }
}
