package it.unicam.cs.ids.hackhub.application.exception;

public class TicketNotAssociatedWithHackathonException extends RuntimeException {
    public TicketNotAssociatedWithHackathonException() {
        super("Ticket is not associated with the specified hackathon");
    }
}
