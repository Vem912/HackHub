package it.unicam.cs.ids.hackhub.application.dto.result.ticketing;

import it.unicam.cs.ids.hackhub.domain.enums.TicketState;
import it.unicam.cs.ids.hackhub.domain.valueobject.ids.TeamId;
import it.unicam.cs.ids.hackhub.domain.valueobject.ids.TicketId;

import java.time.LocalDateTime;

public record TicketResult(
        TicketId ticketId,
        TeamId requesterId,
        String subject,
        LocalDateTime createdAt,
        TicketState state
) {
}
