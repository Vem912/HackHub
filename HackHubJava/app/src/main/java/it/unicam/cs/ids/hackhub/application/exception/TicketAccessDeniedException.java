package it.unicam.cs.ids.hackhub.application.exception;

public class TicketAccessDeniedException extends RuntimeException {
    public TicketAccessDeniedException() {
        super("The user is not allowed to access this ticket.");
    }
}
