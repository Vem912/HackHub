package it.unicam.cs.ids.hackhub.application.exception;

/** A temporary or technical failure returned by the payment provider. */
public class PaymentProviderException extends RuntimeException {
    public PaymentProviderException(String message, Throwable cause) {
        super(message, cause);
    }
}
