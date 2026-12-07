package com.wompi.automation.models;

import com.fasterxml.jackson.annotation.JsonInclude;
import com.fasterxml.jackson.annotation.JsonProperty;

/** Cuerpo de POST /transactions. Los campos nulos se omiten (sirve para probar campos faltantes). */
@JsonInclude(JsonInclude.Include.NON_NULL)
public record TransactionRequest(
        @JsonProperty("acceptance_token") String acceptanceToken,
        @JsonProperty("amount_in_cents") Number amountInCents,
        @JsonProperty("currency") String currency,
        @JsonProperty("signature") String signature,
        @JsonProperty("customer_email") String customerEmail,
        @JsonProperty("reference") String reference,
        @JsonProperty("payment_method") PaymentMethod paymentMethod) {

    public record PaymentMethod(
            @JsonProperty("type") String type,
            @JsonProperty("phone_number") String phoneNumber) {
    }
}
