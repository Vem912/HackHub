package it.unicam.cs.ids.hackhub.application.service.ticketing;

import it.unicam.cs.ids.hackhub.application.dto.command.OpenTicketCommand;
import it.unicam.cs.ids.hackhub.application.dto.result.OpenTicketResult;
import it.unicam.cs.ids.hackhub.application.exception.*;
import it.unicam.cs.ids.hackhub.application.port.in.ticketing.OpenTicketUseCase;
import it.unicam.cs.ids.hackhub.application.port.out.HackathonRepository;
import it.unicam.cs.ids.hackhub.application.port.out.TeamHackathonRegistrationRepository;
import it.unicam.cs.ids.hackhub.application.port.out.TeamRepository;
import it.unicam.cs.ids.hackhub.application.port.out.TicketsRepository;
import it.unicam.cs.ids.hackhub.domain.entity.Ticket;
import it.unicam.cs.ids.hackhub.domain.enums.HackathonState;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.Objects;

/** Service for opening tickets. */
@Service
public class OpenTicketService implements OpenTicketUseCase {
    private final TicketsRepository ticketRepository;
    private final HackathonRepository hackathonRepository;
    private final TeamRepository teamRepository;
    private final TeamHackathonRegistrationRepository registrationRepository;

    public OpenTicketService(
        TicketsRepository ticketRepository,
        HackathonRepository hackathonRepository,
        TeamRepository teamRepository,
        TeamHackathonRegistrationRepository registrationRepository
    ) {
        this.ticketRepository = ticketRepository;
        this.hackathonRepository = hackathonRepository;
        this.teamRepository = teamRepository;
        this.registrationRepository = registrationRepository;
    }

    /**
     * Opens a ticket for a hackathon. The user must be a member of the team, the hackathon must be in progress, and the team must be registered for the hackathon.
     * @param command OpenTicketCommand containing the user ID, team ID, hackathon ID, subject, and message for the ticket.
     * @return OpenTicketResult containing the ID of the newly created ticket.
     */
    @Override
    public OpenTicketResult openTicket(OpenTicketCommand command) {
        Objects.requireNonNull(command, "command cannot be null");

        var team = teamRepository.findById(command.teamId())
                .orElseThrow(TeamNotFoundException::new);

        if (!team.members().contains(command.userId())) {
            throw new TeamMemberNotAuthorizedException();
        }
        var hackathon = hackathonRepository.findById(command.hackathonId())
                .orElseThrow(HackathonNotFoundException::new);

        if (hackathon.state() != HackathonState.IN_PROGRESS) {
            throw new HackathonNotInProgressException();
        }
        if (!registrationRepository.isRegistered(command.teamId(), command.hackathonId())) {
            throw new TeamNotRegisteredException();
        }

        var ticket = Ticket.open(
                command.userId(),
                command.teamId(),
                command.hackathonId(),
                command.subject(),
                command.message(),
                LocalDateTime.now()
        );

        ticketRepository.save(ticket);
        return new OpenTicketResult(ticket.id());
    }
}
