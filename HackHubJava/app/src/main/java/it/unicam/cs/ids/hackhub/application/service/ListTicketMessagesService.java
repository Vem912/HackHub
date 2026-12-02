package it.unicam.cs.ids.hackhub.application.service;

import it.unicam.cs.ids.hackhub.application.dto.command.ticketing.ListTicketMessagesCommand;
import it.unicam.cs.ids.hackhub.application.dto.result.ticketing.TicketMessageResult;
import it.unicam.cs.ids.hackhub.application.exception.HackathonNotFoundException;
import it.unicam.cs.ids.hackhub.application.exception.TeamNotFoundException;
import it.unicam.cs.ids.hackhub.application.exception.TicketAccessDeniedException;
import it.unicam.cs.ids.hackhub.application.exception.TicketNotFoundException;
import it.unicam.cs.ids.hackhub.application.port.in.ticketing.ListTicketMessagesUseCase;
import it.unicam.cs.ids.hackhub.application.port.out.HackathonRepository;
import it.unicam.cs.ids.hackhub.application.port.out.TeamHackathonRegistrationRepository;
import it.unicam.cs.ids.hackhub.application.port.out.TeamRepository;
import it.unicam.cs.ids.hackhub.application.port.out.TicketsRepository;
import it.unicam.cs.ids.hackhub.domain.entity.Hackathon;
import it.unicam.cs.ids.hackhub.domain.entity.Ticket;
import it.unicam.cs.ids.hackhub.domain.enums.StaffRole;
import it.unicam.cs.ids.hackhub.domain.valueobject.ids.UserId;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Objects;

@Service
public class ListTicketMessagesService implements ListTicketMessagesUseCase {

    private final TicketsRepository ticketsRepository;
    private final HackathonRepository hackathonRepository;
    private final TeamRepository teamRepository;
    private final TeamHackathonRegistrationRepository teamHackathonRegistrationRepository;

    public ListTicketMessagesService(
            TicketsRepository ticketsRepository,
            HackathonRepository hackathonRepository,
            TeamRepository teamRepository,
            TeamHackathonRegistrationRepository teamHackathonRegistrationRepository
    ) {
        this.ticketsRepository = Objects.requireNonNull(ticketsRepository, "ticketsRepository cannot be null");
        this.hackathonRepository = Objects.requireNonNull(hackathonRepository, "hackathonRepository cannot be null");
        this.teamRepository = Objects.requireNonNull(teamRepository, "teamRepository cannot be null");
        this.teamHackathonRegistrationRepository = Objects.requireNonNull(
                teamHackathonRegistrationRepository, "teamHackathonRegistrationRepository cannot be null");
    }

    @Override
    public List<TicketMessageResult> listTicketMessages(ListTicketMessagesCommand command) {
        Objects.requireNonNull(command, "command cannot be null");

        var ticketId = Objects.requireNonNull(command.ticketId(), "ticketId cannot be null");
        var userId = Objects.requireNonNull(command.userId(), "userId cannot be null");

        var ticket = ticketsRepository.findById(ticketId)
                .orElseThrow(TicketNotFoundException::new);
        var hackathon = hackathonRepository.findById(ticket.hackathonId())
                .orElseThrow(HackathonNotFoundException::new);

        authorizeMessageAccess(ticket, hackathon, userId);

        return ticket.messages().stream()
                .map(message -> new TicketMessageResult(
                        message.id(),
                        message.senderId(),
                        message.author(),
                        message.text(),
                        message.sentAt()))
                .toList();
    }

    private void authorizeMessageAccess(Ticket ticket, Hackathon hackathon, UserId userId) {
        var isMentor = hackathon.roleOf(userId)
                .filter(role -> role == StaffRole.MENTOR)
                .isPresent();

        if (isMentor) {
            return;
        }

        var team = teamRepository.findById(ticket.requesterId())
                .orElseThrow(TeamNotFoundException::new);

        if (!team.isMember(userId)
                || !teamHackathonRegistrationRepository.isRegistered(team.id(), hackathon.id())) {
            throw new TicketAccessDeniedException();
        }
    }
}
