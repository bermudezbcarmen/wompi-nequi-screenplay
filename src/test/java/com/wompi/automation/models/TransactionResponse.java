package com.wompi.automation.models;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonProperty;

@JsonIgnoreProperties(ignoreUnknown = true)
public record TransactionResponse(@JsonProperty("data") Data data) {

    @JsonIgnoreProperties(ignoreUnknown = true)
    public record Data(
            @JsonProperty("id") String id,
            @JsonProperty("status") String status,
            @JsonProperty("reference") String reference,
            @JsonProperty("amount_in_cents") Long amountInCents,
            @JsonProperty("currency") String currency,
            @JsonProperty("status_message") String statusMessage) {
    }
}
