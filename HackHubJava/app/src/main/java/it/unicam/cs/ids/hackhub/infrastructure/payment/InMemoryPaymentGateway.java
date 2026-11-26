package it.unicam.cs.ids.hackhub.infrastructure.payment;

import it.unicam.cs.ids.hackhub.application.dto.payment.PrizePaymentRequest;
import it.unicam.cs.ids.hackhub.application.dto.payment.PrizePaymentResult;
import it.unicam.cs.ids.hackhub.application.exception.PaymentMethodException;
import it.unicam.cs.ids.hackhub.application.port.out.PaymentGateway;
import org.springframework.stereotype.Component;

import java.util.UUID;

/**
 * Development adapter for the payment port.
 * Replace this adapter with the selected provider integration.
 */
@Component
public class InMemoryPaymentGateway implements PaymentGateway {
    @Override
    public PrizePaymentResult pay(PrizePaymentRequest request) {
        if (request.paymentDetails().value().isBlank()) {
            throw new PaymentMethodException("Payment details are invalid");
        }
        return new PrizePaymentResult(UUID.randomUUID().toString());
    }
}
