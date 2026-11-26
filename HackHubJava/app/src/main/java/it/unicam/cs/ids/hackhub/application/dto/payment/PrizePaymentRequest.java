package it.unicam.cs.ids.hackhub.application.dto.payment;

import it.unicam.cs.ids.hackhub.domain.valueobject.PaymentDetails;
import it.unicam.cs.ids.hackhub.domain.valueobject.ids.HackathonId;
import it.unicam.cs.ids.hackhub.domain.valueobject.ids.TeamId;

import java.math.BigDecimal;
import java.util.Objects;

/** Data sent to the external prize payment provider. */
public record PrizePaymentRequest(
        HackathonId hackathonId,
        TeamId teamId,
        BigDecimal amount,
        PaymentDetails paymentDetails
) {
    public PrizePaymentRequest {
        Objects.requireNonNull(hackathonId, "hackathonId cannot be null");
        Objects.requireNonNull(teamId, "teamId cannot be null");
        Objects.requireNonNull(amount, "amount cannot be null");
        if (amount.signum() < 0) {
            throw new IllegalArgumentException("amount cannot be negative");
        }
        Objects.requireNonNull(paymentDetails, "paymentDetails cannot be null");
    }
}
