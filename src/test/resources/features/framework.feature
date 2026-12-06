Feature: Wompi framework initialization
  Verifies that the API automation base can load configuration without making a payment.

  Scenario: Load the configured Sandbox environment
    Given the QA actor is ready
    Then the Wompi base URL is configured
