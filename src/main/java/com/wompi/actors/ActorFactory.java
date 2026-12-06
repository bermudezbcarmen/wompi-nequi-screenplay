package com.wompi.actors;

import com.wompi.abilities.CallAnApi;
import com.wompi.config.EnvironmentConfig;

public final class ActorFactory {

    private ActorFactory() {
    }

    public static Actor createQaActor(EnvironmentConfig config) {
        return new Actor("QA Wompi", new CallAnApi(config));
    }
}
