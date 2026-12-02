package it.unicam.cs.ids.hackhub.application.exception;

public class TicketNotFoundException extends RuntimeException {
    public TicketNotFoundException() {
        super("The ticket was not found.");
    }
}
