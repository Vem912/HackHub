package it.unicam.cs.ids.hackhub.application.exception;

/**
 * Exception thrown when a mentor is not authorized to access certain resources.
 */
public class MentorNotAuthorizedException extends RuntimeException {
    public MentorNotAuthorizedException() {
        super("Mentor is not authorized to access this resource.");
    }
}
