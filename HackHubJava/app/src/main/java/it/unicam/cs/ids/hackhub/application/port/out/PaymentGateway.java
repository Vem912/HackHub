package it.unicam.cs.ids.hackhub.application.port.out;

import it.unicam.cs.ids.hackhub.application.dto.payment.PrizePaymentRequest;
import it.unicam.cs.ids.hackhub.application.dto.payment.PrizePaymentResult;

/** Outbound port for paying a hackathon prize through an external provider. */
public interface PaymentGateway {
    PrizePaymentResult pay(PrizePaymentRequest request);
}
