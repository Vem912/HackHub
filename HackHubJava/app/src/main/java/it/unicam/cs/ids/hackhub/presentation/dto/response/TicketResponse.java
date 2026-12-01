package it.unicam.cs.ids.hackhub.presentation.dto.response;

import java.time.LocalDateTime;
import java.util.UUID;

public record TicketResponse(
        UUID ticketId,
        UUID requesterId,
        String subject,
        LocalDateTime createdAt,
        String state
) {
}
