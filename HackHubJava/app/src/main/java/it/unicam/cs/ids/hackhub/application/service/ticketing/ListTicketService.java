package it.unicam.cs.ids.hackhub.application.service.ticketing;

import it.unicam.cs.ids.hackhub.application.dto.command.ticketing.ListHackathonTicketsCommand;
import it.unicam.cs.ids.hackhub.application.dto.command.ticketing.ListTeamTicketsCommand;
import it.unicam.cs.ids.hackhub.application.dto.result.ticketing.TicketResult;
import it.unicam.cs.ids.hackhub.application.port.in.ticketing.ListTicketsUseCase;
import it.unicam.cs.ids.hackhub.application.port.out.HackathonRepository;
import it.unicam.cs.ids.hackhub.application.port.out.TeamRepository;
import it.unicam.cs.ids.hackhub.application.port.out.TicketsRepository;
import org.springframework.stereotype.Service;

import java.util.List;

/** Lists tickets for hackathons and teams. */
@Service
public class ListTicketService implements ListTicketsUseCase{
    private final TicketsRepository ticketRepository;
    private final HackathonRepository hackathonRepository;
    private final TeamRepository teamRepository;

    public ListTicketService(
            TicketsRepository ticketRepository,
            HackathonRepository hackathonRepository,
            TeamRepository teamRepository
    ) {
        this.ticketRepository = ticketRepository;
        this.hackathonRepository = hackathonRepository;
        this.teamRepository = teamRepository;
    }

    /**
     * Lists tickets for a specific hackathon.
     *
     * @param command The command containing the hackathon ID.
     * @return A list of ticket results.
     */
    @Override
    public List<TicketResult> listHackathonTickets(ListHackathonTicketsCommand command) {
        //TODO: Implement the logic to list tickets for a specific hackathon using the ticketRepository and hackathonRepository.
        return List.of();
    }

    /**
     * Lists tickets for a specific team.
     *
     * @param command The command containing the team ID.
     * @return A list of ticket results.
     */
    @Override
    public List<TicketResult> listTeamTickets(ListTeamTicketsCommand command) {
        //TODO: Implement the logic to list tickets for a specific team using the ticketRepository and teamRepository.
        return List.of();
    }
}
