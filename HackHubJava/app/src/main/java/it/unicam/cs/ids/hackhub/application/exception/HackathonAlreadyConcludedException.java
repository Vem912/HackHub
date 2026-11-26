package it.unicam.cs.ids.hackhub.application.exception;

/** The hackathon has already been concluded. */
public class HackathonAlreadyConcludedException extends RuntimeException {
    public HackathonAlreadyConcludedException() {
        super("The hackathon is already concluded.");
    }
}
