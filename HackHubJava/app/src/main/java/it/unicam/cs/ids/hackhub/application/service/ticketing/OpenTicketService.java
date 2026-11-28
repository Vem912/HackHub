package it.unicam.cs.ids.hackhub.application.service.ticketing;

import it.unicam.cs.ids.hackhub.application.dto.command.OpenTicketCommand;
import it.unicam.cs.ids.hackhub.application.dto.result.OpenTicketResult;
import it.unicam.cs.ids.hackhub.application.port.in.ticketing.OpenTicketUseCase;
import it.unicam.cs.ids.hackhub.application.port.out.HackathonRepository;
import it.unicam.cs.ids.hackhub.application.port.out.TeamRepository;
import it.unicam.cs.ids.hackhub.application.port.out.TicketRepository;
import org.springframework.stereotype.Service;

@Service
public class OpenTicketService implements OpenTicketUseCase {
    private final TicketRepository ticketRepository;
    private final HackathonRepository hackathonRepository;
    private final TeamRepository teamRepository;



    public OpenTicketService(TicketRepository ticketRepository, HackathonRepository hackathonRepository, TeamRepository teamRepository) {
        this.ticketRepository = ticketRepository;
        this.hackathonRepository = hackathonRepository;
        this.teamRepository = teamRepository;
    }


    @Override
    public OpenTicketResult openTicket(OpenTicketCommand command) {
        return null;
    }
}
