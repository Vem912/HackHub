package it.unicam.cs.ids.hackhub.presentation.dto.response;

import it.unicam.cs.ids.hackhub.presentation.dto.utils.TicketStateFilter;

import java.time.LocalDateTime;
import java.util.UUID;

public record TicketResponse(
        UUID ticketId,
        UUID requesterId,
        String subject,
        LocalDateTime createdAt,
        TicketStateFilter state
) {
}
