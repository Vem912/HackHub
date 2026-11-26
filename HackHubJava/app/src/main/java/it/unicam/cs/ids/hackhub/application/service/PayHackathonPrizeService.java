package it.unicam.cs.ids.hackhub.application.service;

import it.unicam.cs.ids.hackhub.application.dto.command.PayHackathonPrizeCommand;
import it.unicam.cs.ids.hackhub.application.dto.payment.PrizePaymentRequest;
import it.unicam.cs.ids.hackhub.application.exception.HackathonNotConcludedException;
import it.unicam.cs.ids.hackhub.application.exception.HackathonNotFoundException;
import it.unicam.cs.ids.hackhub.application.exception.OrganizerNotAuthorizedException;
import it.unicam.cs.ids.hackhub.application.exception.PaymentMethodException;
import it.unicam.cs.ids.hackhub.application.exception.PaymentProviderException;
import it.unicam.cs.ids.hackhub.application.exception.PrizeAlreadyPaidException;
import it.unicam.cs.ids.hackhub.application.exception.WinnerNotAvailableException;
import it.unicam.cs.ids.hackhub.application.port.in.PayHackathonPrizeUseCase;
import it.unicam.cs.ids.hackhub.application.port.out.HackathonRepository;
import it.unicam.cs.ids.hackhub.application.port.out.PaymentGateway;
import it.unicam.cs.ids.hackhub.application.port.out.TeamRepository;
import it.unicam.cs.ids.hackhub.domain.enums.HackathonState;
import it.unicam.cs.ids.hackhub.domain.enums.PrizePaymentStatus;
import it.unicam.cs.ids.hackhub.domain.enums.StaffRole;
import it.unicam.cs.ids.hackhub.domain.valueobject.ids.HackathonId;
import it.unicam.cs.ids.hackhub.domain.valueobject.ids.UserId;
import org.springframework.stereotype.Service;

import java.util.Objects;

/** Orchestrates the organizer-requested payment of the hackathon prize. */
@Service
public class PayHackathonPrizeService implements PayHackathonPrizeUseCase {
    private final HackathonRepository hackathonRepository;
    private final TeamRepository teamRepository;
    private final PaymentGateway paymentGateway;

    public PayHackathonPrizeService(
            HackathonRepository hackathonRepository,
            TeamRepository teamRepository,
            PaymentGateway paymentGateway
    ) {
        this.hackathonRepository = Objects.requireNonNull(hackathonRepository);
        this.teamRepository = Objects.requireNonNull(teamRepository);
        this.paymentGateway = Objects.requireNonNull(paymentGateway);
    }

    @Override
    public synchronized void pay(PayHackathonPrizeCommand command) {
        Objects.requireNonNull(command, "command cannot be null");
        var hackathon = hackathonRepository.findById(new HackathonId(
                        Objects.requireNonNull(command.hackathonId(), "hackathonId cannot be null")))
                .orElseThrow(HackathonNotFoundException::new);
        var organizerId = new UserId(
                Objects.requireNonNull(command.organizerId(), "organizerId cannot be null"));
        var isOrganizer = hackathon.staffStructure().assignments().stream()
                .anyMatch(assignment -> assignment.userId().equals(organizerId)
                        && assignment.role() == StaffRole.ORGANIZER);
        if (!isOrganizer) {
            throw new OrganizerNotAuthorizedException();
        }
        if (hackathon.state() != HackathonState.CONCLUDED) {
            throw new HackathonNotConcludedException();
        }
        if (hackathon.prizePaymentStatus() == PrizePaymentStatus.PAID) {
            throw new PrizeAlreadyPaidException();
        }
        var winnerId = hackathon.winnerTeamId().orElseThrow(WinnerNotAvailableException::new);
        var team = teamRepository.findById(winnerId)
                .orElseThrow(WinnerNotAvailableException::new);

        try {
            paymentGateway.pay(new PrizePaymentRequest(
                    hackathon.id(), winnerId, hackathon.prize(), team.paymentDetails()));
        } catch (PaymentMethodException | PaymentProviderException exception) {
            throw exception;
        } catch (RuntimeException exception) {
            throw new PaymentProviderException("The payment provider could not complete the prize payment", exception);
        }

        hackathon.markPrizePaid();
        hackathonRepository.save(hackathon);
    }
}
