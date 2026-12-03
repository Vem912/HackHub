package it.unicam.cs.ids.hackhub.application.dto.command.ticketing;

import it.unicam.cs.ids.hackhub.domain.valueobject.ids.HackathonId;
import it.unicam.cs.ids.hackhub.domain.valueobject.ids.TicketId;
import it.unicam.cs.ids.hackhub.domain.valueobject.ids.UserId;

public record AddTicketMessageCommand(
        HackathonId hackathonId,
        TicketId ticketId,
        UserId senderId,
        String message
) {
}
