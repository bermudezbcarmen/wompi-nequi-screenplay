package com.wompi.stepdefinitions;

import com.wompi.hooks.ScenarioHooks;
import com.wompi.questions.ConfiguredBaseUrl;
import io.cucumber.java.en.Given;
import io.cucumber.java.en.Then;

import static org.assertj.core.api.Assertions.assertThat;

public class FrameworkStepDefinitions {

    @Given("the QA actor is ready")
    public void theQaActorIsReady() {
        assertThat(ScenarioHooks.actor().name()).isEqualTo("QA Wompi");
    }

    @Then("the Wompi base URL is configured")
    public void theWompiBaseUrlIsConfigured() {
        assertThat(ScenarioHooks.actor().asksFor(new ConfiguredBaseUrl()))
                .startsWith("https://")
                .doesNotEndWith("/");
    }
}
