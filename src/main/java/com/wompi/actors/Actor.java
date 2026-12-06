package com.wompi.actors;

import com.wompi.abilities.CallAnApi;
import com.wompi.interactions.Interaction;
import com.wompi.questions.Question;

import java.util.Objects;

public record Actor(String name, CallAnApi api) {

    public Actor {
        Objects.requireNonNull(name, "actor name");
        Objects.requireNonNull(api, "API ability");
    }

    public <T> T asksFor(Question<T> question) {
        return question.answeredBy(this);
    }

    public Actor attemptsTo(Interaction interaction) {
        interaction.performAs(this);
        return this;
    }
}
