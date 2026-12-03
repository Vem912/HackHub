package it.unicam.cs.ids.hackhub.application.service.ticketing;

import it.unicam.cs.ids.hackhub.application.dto.command.ticketing.AddTicketMessageCommand;
import it.unicam.cs.ids.hackhub.application.dto.result.ticketing.TicketMessageResult;
import it.unicam.cs.ids.hackhub.application.exception.*;
import it.unicam.cs.ids.hackhub.application.port.in.ticketing.AddTicketMessageUseCase;
import it.unicam.cs.ids.hackhub.application.port.out.HackathonRepository;
import it.unicam.cs.ids.hackhub.application.port.out.TeamHackathonRegistrationRepository;
import it.unicam.cs.ids.hackhub.application.port.out.TeamRepository;
import it.unicam.cs.ids.hackhub.application.port.out.TicketsRepository;
import it.unicam.cs.ids.hackhub.domain.enums.StaffRole;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.Objects;

@Service
public class AddTicketMessageService implements AddTicketMessageUseCase {

    private final TicketsRepository ticketsRepository;
    private final HackathonRepository hackathonRepository;
    private final TeamRepository teamRepository;
    private final TeamHackathonRegistrationRepository teamHackathonRegistrationRepository;

    public AddTicketMessageService(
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
    public TicketMessageResult addTicketMessage(AddTicketMessageCommand command) {
        Objects.requireNonNull(command, "command cannot be null");

        var hackathonId = Objects.requireNonNull(command.hackathonId(), "hackathonId cannot be null");
        var ticketId = Objects.requireNonNull(command.ticketId(), "ticketId cannot be null");
        var senderId = Objects.requireNonNull(command.senderId(), "senderId cannot be null");
        var text = Objects.requireNonNull(command.message(), "message cannot be null");

        var ticket = ticketsRepository.findById(ticketId)
                .orElseThrow(TicketNotFoundException::new);
        if (!ticket.belongsTo(hackathonId)) {
            throw new TicketNotAssociatedWithHackathonException();
        }

        var hackathon = hackathonRepository.findById(hackathonId)
                .orElseThrow(HackathonNotFoundException::new);

        var isMentor = hackathon.roleOf(senderId)
                .filter(role -> role == StaffRole.MENTOR)
                .isPresent();

        try {
            if (isMentor) {
                if (!ticket.isMentorAssignedToTicket(senderId)) {
                    throw new TicketAccessDeniedException();
                }
                ticket.addMentorMessage(senderId, text, LocalDateTime.now());
            } else {
                var team = teamRepository.findById(ticket.requesterId())
                        .orElseThrow(TeamNotFoundException::new);

                if (!team.isMember(senderId)
                        || !teamHackathonRegistrationRepository.isRegistered(team.id(), hackathonId)) {
                    throw new TicketAccessDeniedException();
                }
                ticket.addTeamMessage(senderId, text, LocalDateTime.now());
            }
        } catch (IllegalStateException exception) {
            throw new TicketNotOpenException(exception.getMessage());
        }

        ticketsRepository.save(ticket);

        var message = ticket.messages().getLast();
        return new TicketMessageResult(
                message.id(),
                message.senderId(),
                message.author(),
                message.text(),
                message.sentAt()
        );
    }
}
