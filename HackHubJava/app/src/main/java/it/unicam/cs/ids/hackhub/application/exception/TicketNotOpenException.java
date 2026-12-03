package it.unicam.cs.ids.hackhub.application.exception;

public class TicketNotOpenException extends RuntimeException {
    public TicketNotOpenException(String message) {
        super(message);
    }
}
