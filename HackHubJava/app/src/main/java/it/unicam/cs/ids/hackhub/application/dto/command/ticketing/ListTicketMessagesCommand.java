package it.unicam.cs.ids.hackhub.application.dto.command.ticketing;

import it.unicam.cs.ids.hackhub.domain.valueobject.ids.TicketId;
import it.unicam.cs.ids.hackhub.domain.valueobject.ids.UserId;

public record ListTicketMessagesCommand(
        TicketId ticketId,
        UserId userId
) {
}
