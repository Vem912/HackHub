package it.unicam.cs.ids.hackhub.application.port.in.ticketing;

import it.unicam.cs.ids.hackhub.application.dto.command.ticketing.ListHackathonTicketsCommand;
import it.unicam.cs.ids.hackhub.application.dto.command.ticketing.ListTeamTicketsCommand;
import it.unicam.cs.ids.hackhub.application.dto.result.ticketing.TicketResult;

import java.util.List;

public interface ListTicketsUseCase {

    List<TicketResult> listHackathonTickets(ListHackathonTicketsCommand command);

    List<TicketResult> listTeamTickets(ListTeamTicketsCommand command);
}
