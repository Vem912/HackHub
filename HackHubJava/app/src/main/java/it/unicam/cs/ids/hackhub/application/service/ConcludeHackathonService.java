package it.unicam.cs.ids.hackhub.application.service;

import it.unicam.cs.ids.hackhub.application.dto.command.ConcludeHackathonCommand;
import it.unicam.cs.ids.hackhub.application.exception.HackathonAlreadyConcludedException;
import it.unicam.cs.ids.hackhub.application.exception.HackathonNotFoundException;
import it.unicam.cs.ids.hackhub.application.exception.OrganizerNotAuthorizedException;
import it.unicam.cs.ids.hackhub.application.exception.RankingNotAvailableException;
import it.unicam.cs.ids.hackhub.application.port.in.ConcludeHackathonUseCase;
import it.unicam.cs.ids.hackhub.application.port.out.HackathonRepository;
import it.unicam.cs.ids.hackhub.domain.enums.StaffRole;
import it.unicam.cs.ids.hackhub.domain.enums.HackathonState;
import it.unicam.cs.ids.hackhub.domain.valueobject.ids.HackathonId;
import it.unicam.cs.ids.hackhub.domain.valueobject.ids.UserId;
import org.springframework.stereotype.Service;

import java.util.Objects;

/** Concludes a hackathon and proclaims the first ranked team as winner. */
@Service
public class ConcludeHackathonService implements ConcludeHackathonUseCase {
    private final HackathonRepository hackathonRepository;

    public ConcludeHackathonService(HackathonRepository hackathonRepository) {
        this.hackathonRepository = Objects.requireNonNull(hackathonRepository);
    }

    @Override
    public void conclude(ConcludeHackathonCommand command) {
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
        if (hackathon.state() == HackathonState.CONCLUDED) {
            throw new HackathonAlreadyConcludedException();
        }
        if (!hackathon.isEvaluationCompleted() || hackathon.ranking().isEmpty()) {
            throw new RankingNotAvailableException();
        }

        hackathon.concludeWithWinner(hackathon.ranking().getFirst().teamId());
        hackathonRepository.save(hackathon);
    }
}
