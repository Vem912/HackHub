package it.unicam.cs.ids.hackhub.domain.valueobject.ids;

import java.util.UUID;

public record TicketMessageId(UUID id) {
    public TicketMessageId {
        java.util.Objects.requireNonNull(id, "TicketMessageId cannot be null");
    }

    public static TicketMessageId generate() {
        return new TicketMessageId(UUID.randomUUID());
    }
}
