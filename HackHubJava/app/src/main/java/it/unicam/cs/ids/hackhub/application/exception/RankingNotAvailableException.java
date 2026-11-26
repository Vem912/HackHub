package it.unicam.cs.ids.hackhub.application.exception;

/** The hackathon has no ranking available for viewing or conclusion. */
public class RankingNotAvailableException extends RuntimeException {
    public RankingNotAvailableException() {
        super("The ranking is not available for this hackathon.");
    }
}
