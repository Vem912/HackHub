package it.unicam.cs.ids.hackhub.presentation.dto.response;

import java.time.LocalDateTime;
import java.util.UUID;

public record TicketMessageResponse(
        UUID messageId,
        UUID ticketId,
        UUID senderId,
        String type,
        String content,
        LocalDateTime timestamp
) {
}
