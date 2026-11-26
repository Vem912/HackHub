package it.unicam.cs.ids.hackhub.application.exception;

/** The prize can only be paid after the hackathon is concluded. */
public class HackathonNotConcludedException extends RuntimeException {
    public HackathonNotConcludedException() {
        super("The hackathon must be concluded before paying the prize.");
    }
}
