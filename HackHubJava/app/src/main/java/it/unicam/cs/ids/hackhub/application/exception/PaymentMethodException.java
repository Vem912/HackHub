package it.unicam.cs.ids.hackhub.application.exception;

/** The winner's payment details cannot be used by the payment provider. */
public class PaymentMethodException extends RuntimeException {
    public PaymentMethodException(String message) {
        super(message);
    }

    public PaymentMethodException(String message, Throwable cause) {
        super(message, cause);
    }
}
