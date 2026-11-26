package it.unicam.cs.ids.hackhub.application.exception;

/** The hackathon prize has already been paid. */
public class PrizeAlreadyPaidException extends RuntimeException {
    public PrizeAlreadyPaidException() {
        super("The hackathon prize has already been paid.");
    }
}
