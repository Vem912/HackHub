package it.unicam.cs.ids.hackhub.application.exception;

public class TeamNotRegisteredException extends TeamRegistrationException {
    public TeamNotRegisteredException() {
        super("Team is not registered for this hackathon");
    }
}
