package it.unicam.cs.ids.hackhub.domain.valueobject.ids;

import java.util.Objects;
import java.util.UUID;

public record TicketId(UUID id) {

    public TicketId {
        Objects.requireNonNull(id, "TicketId cannot be null");
    }

    public static TicketId generate() {
        return new TicketId(UUID.randomUUID());
    }
}
