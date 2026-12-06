package com.wompi.hooks;

import com.wompi.actors.Actor;
import com.wompi.actors.ActorFactory;
import com.wompi.config.EnvironmentConfig;
import io.cucumber.java.After;
import io.cucumber.java.Before;

public class ScenarioHooks {

    private static final ThreadLocal<Actor> ACTOR = new ThreadLocal<>();

    @Before
    public void initializeScenario() {
        EnvironmentConfig config = EnvironmentConfig.fromEnvironment();
        ACTOR.set(ActorFactory.createQaActor(config));
    }

    @After
    public void cleanupScenario() {
        ACTOR.remove();
    }

    public static Actor actor() {
        Actor actor = ACTOR.get();
        if (actor == null) {
            throw new IllegalStateException("The scenario actor was not initialized");
        }
        return actor;
    }
}
