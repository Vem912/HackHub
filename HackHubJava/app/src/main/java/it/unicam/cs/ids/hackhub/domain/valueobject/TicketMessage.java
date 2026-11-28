package it.unicam.cs.ids.hackhub.domain.valueobject;

import it.unicam.cs.ids.hackhub.domain.enums.TicketMessageAuthor;
import it.unicam.cs.ids.hackhub.domain.valueobject.ids.TicketMessageId;
import it.unicam.cs.ids.hackhub.domain.valueobject.ids.UserId;

import java.time.LocalDateTime;
import java.util.Objects;

public record TicketMessage(
        TicketMessageId id,
        UserId senderId,
        TicketMessageAuthor author,
        String text,
        LocalDateTime sentAt
) {
    public TicketMessage {
        Objects.requireNonNull(id, "id cannot be null");
        Objects.requireNonNull(senderId, "senderId cannot be null");
        Objects.requireNonNull(author, "author cannot be null");
        Objects.requireNonNull(sentAt, "sentAt cannot be null");

        Objects.requireNonNull(text, "text cannot be null");
        if (text.isBlank()) {
            throw new IllegalArgumentException("text cannot be blank");
        }
        text = text.trim();
    }

    public static TicketMessage fromTeam(
            UserId senderId, String text, LocalDateTime sentAt) {
        return new TicketMessage(
                TicketMessageId.generate(), senderId, TicketMessageAuthor.TEAM, text, sentAt);
    }

    public static TicketMessage fromMentor(
            UserId senderId, String text, LocalDateTime sentAt) {
        return new TicketMessage(
                TicketMessageId.generate(), senderId, TicketMessageAuthor.MENTOR, text, sentAt);
    }
}