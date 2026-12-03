package it.unicam.cs.ids.hackhub.application.port.in.ticketing;

import it.unicam.cs.ids.hackhub.application.dto.command.ticketing.TakeInChargeTicketCommand;

public interface TakeInChargeTicketUseCase {

    void takeInChargeTicket(TakeInChargeTicketCommand command);
}
