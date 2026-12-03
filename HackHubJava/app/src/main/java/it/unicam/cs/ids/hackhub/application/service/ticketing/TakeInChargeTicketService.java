package it.unicam.cs.ids.hackhub.application.service.ticketing;

import it.unicam.cs.ids.hackhub.application.dto.command.ticketing.TakeInChargeTicketCommand;
import it.unicam.cs.ids.hackhub.application.exception.*;
import it.unicam.cs.ids.hackhub.application.port.in.ticketing.TakeInChargeTicketUseCase;
import it.unicam.cs.ids.hackhub.application.port.out.HackathonRepository;
import it.unicam.cs.ids.hackhub.application.port.out.TicketsRepository;
import it.unicam.cs.ids.hackhub.domain.enums.StaffRole;
import org.springframework.stereotype.Service;

import java.util.Objects;

@Service
public class TakeInChargeTicketService implements TakeInChargeTicketUseCase {
    private final TicketsRepository ticketsRepository;
    private final HackathonRepository hackathonRepository;

    public TakeInChargeTicketService(
            TicketsRepository ticketsRepository,
            HackathonRepository hackathonRepository
    ) {
        this.ticketsRepository = Objects.requireNonNull(ticketsRepository);
        this.hackathonRepository = Objects.requireNonNull(hackathonRepository);
    }

    @Override
    public void takeInChargeTicket(TakeInChargeTicketCommand command) {
        Objects.requireNonNull(command, "command cannot be null");

        var ticketId = Objects.requireNonNull(command.ticketId(), "ticketId cannot be null");
        var hackathonId = Objects.requireNonNull(command.hackathonId(), "hackathonId cannot be null");
        var mentorId = Objects.requireNonNull(command.staffId(), "staffId cannot be null");

        var ticket = ticketsRepository.findById(ticketId)
                .orElseThrow(TicketNotFoundException::new);

        if (!ticket.belongsTo(hackathonId)) {
            throw new TicketNotAssociatedWithHackathonException();
        }

        var hackathon = hackathonRepository.findById(hackathonId)
                .orElseThrow(HackathonNotFoundException::new);

        if (hackathon.roleOf(mentorId).filter(role -> role == StaffRole.MENTOR).isEmpty()) {
            throw new MentorNotAuthorizedException();
        }
        try {
            ticket.takeInCharge(mentorId);
        } catch (IllegalStateException e) {
            throw new TicketNotOpenException(e.getMessage());
        }
        ticketsRepository.save(ticket);
    }
}
