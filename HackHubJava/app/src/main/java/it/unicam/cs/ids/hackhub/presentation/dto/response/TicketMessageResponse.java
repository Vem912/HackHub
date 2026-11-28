package it.unicam.cs.ids.hackhub.presentation.dto.response;

import it.unicam.cs.ids.hackhub.presentation.dto.utils.TicketMessageType;

import java.time.LocalDateTime;
import java.util.UUID;

public record TicketMessageResponse(
        UUID messageId,
        UUID ticketId,
        UUID senderId,
        TicketMessageType type,
        String content,
        LocalDateTime timestamp
) {
}
