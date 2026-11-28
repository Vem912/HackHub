package it.unicam.cs.ids.hackhub.domain.entity;

import it.unicam.cs.ids.hackhub.domain.enums.TicketState;
import it.unicam.cs.ids.hackhub.domain.valueobject.TicketMessage;
import it.unicam.cs.ids.hackhub.domain.valueobject.ids.HackathonId;
import it.unicam.cs.ids.hackhub.domain.valueobject.ids.TeamId;
import it.unicam.cs.ids.hackhub.domain.valueobject.ids.TicketId;
import it.unicam.cs.ids.hackhub.domain.valueobject.ids.UserId;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
import java.util.Optional;

public class Ticket {
    private final TicketId id;
    private final TeamId requesterId;
    private final HackathonId hackathonId;
    private final String subject;
    private final LocalDateTime createdAt;
    private final List<TicketMessage> messages = new ArrayList<>();

    private TicketState state;
    private UserId mentorId;

    private Ticket(
            TicketId id,
            TeamId requesterId,
            HackathonId hackathonId,
            String subject,
            LocalDateTime createdAt
    ) {
        this.id = Objects.requireNonNull(id, "id cannot be null");
        this.requesterId = Objects.requireNonNull(requesterId, "requesterId cannot be null");
        this.hackathonId = Objects.requireNonNull(hackathonId, "hackathonId cannot be null");
        this.subject = requireText(subject, "subject");
        this.createdAt = Objects.requireNonNull(createdAt, "createdAt cannot be null");
        this.state = TicketState.OPEN;
    }

    public static Ticket open(
            UserId initialSenderId,
            TeamId requesterId,
            HackathonId hackathonId,
            String subject,
            String initialMessage,
            LocalDateTime createdAt
    ) {
        var ticket = new Ticket(
                TicketId.generate(), requesterId, hackathonId, subject, createdAt);
        ticket.messages.add(TicketMessage.fromTeam(
                initialSenderId, initialMessage, createdAt));
        return ticket;
    }

    public void takeInCharge(UserId mentorId) {
        Objects.requireNonNull(mentorId, "mentorId cannot be null");
        if (state != TicketState.OPEN) {
            throw new IllegalStateException("Ticket is not pending");
        }
        this.mentorId = mentorId;
        this.state = TicketState.IN_PROGRESS;
    }

    public void close() {
        if (state != TicketState.IN_PROGRESS) {
            throw new IllegalStateException("Ticket is not in progress");
        }
        this.state = TicketState.CLOSED;
    }

    public void addMessage(UserId senderId, String text, LocalDateTime sentAt) {
        if (state != TicketState.IN_PROGRESS) {
            throw new IllegalStateException("Ticket is not in progress");
        }
        if (senderId.equals(mentorId)) {
            addMentorMessage(senderId, text, sentAt);
        } else {
            addTeamMessage(senderId, text, sentAt);
        }
    }

    private void addTeamMessage(UserId senderId, String text, LocalDateTime sentAt) {
        messages.add(TicketMessage.fromTeam(senderId, text, sentAt));
    }

    private void addMentorMessage(UserId senderId, String text, LocalDateTime sentAt) {
        messages.add(TicketMessage.fromMentor(senderId, text, sentAt));
    }

    public TicketId id() { return id; }
    public TeamId requesterId() { return requesterId; }
    public HackathonId hackathonId() { return hackathonId; }
    public Optional<UserId> mentorId() { return Optional.ofNullable(mentorId); }
    public String subject() { return subject; }
    public TicketState state() { return state; }
    public LocalDateTime createdAt() { return createdAt; }
    public List<TicketMessage> messages() { return List.copyOf(messages); }

    private static String requireText(String value, String field) {
        Objects.requireNonNull(value, field + " cannot be null");
        if (value.isBlank()) {
            throw new IllegalArgumentException(field + " cannot be blank");
        }
        return value.trim();
    }
}