package it.unicam.cs.ids.hackhub.application.exception;

/** The concluded hackathon has no winner. */
public class WinnerNotAvailableException extends RuntimeException {
    public WinnerNotAvailableException() {
        super("No winning team is available for this hackathon.");
    }
}
