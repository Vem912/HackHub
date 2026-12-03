package it.unicam.cs.ids.hackhub.application.port.in.ticketing;

import it.unicam.cs.ids.hackhub.application.dto.command.ticketing.AddTicketMessageCommand;
import it.unicam.cs.ids.hackhub.application.dto.result.ticketing.TicketMessageResult;

public interface AddTicketMessageUseCase {

    TicketMessageResult addTicketMessage(AddTicketMessageCommand command);
}
