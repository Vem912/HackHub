package it.unicam.cs.ids.hackhub.application.dto.result.ticketing;

import it.unicam.cs.ids.hackhub.domain.enums.TicketMessageAuthor;
import it.unicam.cs.ids.hackhub.domain.valueobject.ids.TicketMessageId;
import it.unicam.cs.ids.hackhub.domain.valueobject.ids.UserId;

import java.time.LocalDateTime;

public record TicketMessageResult(
        TicketMessageId messageId,
        UserId senderId,
        TicketMessageAuthor authorType,
        String content,
        LocalDateTime timestamp
) {

}
