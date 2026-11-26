package it.unicam.cs.ids.hackhub.application.dto.payment;

import java.util.Objects;

/** Result returned by the external prize payment provider. */
public record PrizePaymentResult(String providerPaymentId) {
    public PrizePaymentResult {
        Objects.requireNonNull(providerPaymentId, "providerPaymentId cannot be null");
        if (providerPaymentId.isBlank()) {
            throw new IllegalArgumentException("providerPaymentId cannot be blank");
        }
    }
}
