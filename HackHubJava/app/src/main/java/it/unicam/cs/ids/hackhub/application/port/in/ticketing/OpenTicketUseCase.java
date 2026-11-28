package it.unicam.cs.ids.hackhub.application.port.in.ticketing;

import it.unicam.cs.ids.hackhub.application.dto.command.OpenTicketCommand;
import it.unicam.cs.ids.hackhub.application.dto.result.OpenTicketResult;

public interface OpenTicketUseCase {
    OpenTicketResult openTicket(OpenTicketCommand command);
}
