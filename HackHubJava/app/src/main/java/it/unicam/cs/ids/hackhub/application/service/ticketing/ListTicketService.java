package it.unicam.cs.ids.hackhub.application.service.ticketing;

import it.unicam.cs.ids.hackhub.application.dto.command.ticketing.ListHackathonTicketsCommand;
import it.unicam.cs.ids.hackhub.application.dto.command.ticketing.ListTeamTicketsCommand;
import it.unicam.cs.ids.hackhub.application.dto.result.ticketing.TicketResult;
import it.unicam.cs.ids.hackhub.application.exception.*;
import it.unicam.cs.ids.hackhub.application.port.in.ticketing.ListTicketsUseCase;
import it.unicam.cs.ids.hackhub.application.port.out.HackathonRepository;
import it.unicam.cs.ids.hackhub.application.port.out.TeamHackathonRegistrationRepository;
import it.unicam.cs.ids.hackhub.application.port.out.TeamRepository;
import it.unicam.cs.ids.hackhub.application.port.out.TicketsRepository;
import it.unicam.cs.ids.hackhub.domain.enums.StaffRole;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Objects;

/** Lists tickets for hackathons and teams. */
@Service
public class ListTicketService implements ListTicketsUseCase{
    private final TicketsRepository ticketRepository;
    private final HackathonRepository hackathonRepository;
    private final TeamRepository teamRepository;
    private final TeamHackathonRegistrationRepository teamHackathonRegistrationRepository;

    public ListTicketService(
            TicketsRepository ticketRepository,
            HackathonRepository hackathonRepository,
            TeamRepository teamRepository, TeamHackathonRegistrationRepository teamHackathonRegistrationRepository
    ) {
        this.ticketRepository = ticketRepository;
        this.hackathonRepository = hackathonRepository;
        this.teamRepository = teamRepository;
        this.teamHackathonRegistrationRepository = teamHackathonRegistrationRepository;
    }

    /**
     * Lists tickets for a specific hackathon.
     *
     * @param command The command containing the hackathon ID.
     * @return A list of ticket results.
     */
    @Override
    public List<TicketResult> listHackathonTickets(ListHackathonTicketsCommand command) {
        Objects.requireNonNull(command, "command cannot be null");

        var hackathon = hackathonRepository.findById(
                Objects.requireNonNull(command.hackathonId(), "hackathonId cannot be null"))
                .orElseThrow(HackathonNotFoundException::new);

        var mentorId = Objects.requireNonNull(command.userId(), "userId cannot be null");
        var isMentor = hackathon.roleOf(mentorId)
                .map(role -> role == StaffRole.MENTOR)
                .isPresent();
        if (!isMentor) {
            throw new MentorNotAuthorizedException();
        }

        return ticketRepository.findAllByHackathonId(hackathon.id()).stream()
                .map(ticket -> new TicketResult(
                        ticket.id(),
                        ticket.requesterId(),
                        ticket.subject(),
                        ticket.createdAt(),
                        ticket.state()))
                .toList();
    }

    /**
     * Lists tickets for a specific team.
     *
     * @param command The command containing the team ID.
     * @return A list of ticket results.
     */
    @Override
    public List<TicketResult> listTeamTickets(ListTeamTicketsCommand command) {
        Objects.requireNonNull(command, "command cannot be null");

        var hackathonId = Objects.requireNonNull(
                command.hackathonId(), "hackathonId cannot be null");
        hackathonRepository.findById(hackathonId)
                .orElseThrow(HackathonNotFoundException::new);

        var teamId = Objects.requireNonNull(command.teamId(), "teamId cannot be null");
        var team = teamRepository.findById(teamId)
                .orElseThrow(TeamNotFoundException::new);

        var memberId = Objects.requireNonNull(
                command.teamMemberId(), "teamMemberId cannot be null");
        if (!team.isMember(memberId)) {
            throw new TeamMemberNotAuthorizedException();
        }

        if (!teamHackathonRegistrationRepository.isRegistered(teamId, hackathonId)) {
            throw new TeamNotRegisteredException();
        }

        return ticketRepository.findByTeamAndHackathonId(teamId, hackathonId).stream()
                .map(ticket -> new TicketResult(
                        ticket.id(),
                        ticket.requesterId(),
                        ticket.subject(),
                        ticket.createdAt(),
                        ticket.state()))
                .toList();
    }
}
