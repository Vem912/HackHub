package it.unicam.cs.ids.hackhub.application.port.in.ticketing;

import it.unicam.cs.ids.hackhub.application.dto.command.ticketing.ListTicketMessagesCommand;
import it.unicam.cs.ids.hackhub.application.dto.result.ticketing.TicketMessageResult;

import java.util.List;

public interface ListTicketMessagesUseCase {
    /**
     * Lists messages for a specific ticket.
     *
     * @param command The command containing the ticket ID and user ID.
     * @return A list of ticket message results.
     */
    List<TicketMessageResult> listTicketMessages(ListTicketMessagesCommand command);
}
