package it.unicam.cs.ids.hackhub.application.service;

import it.unicam.cs.ids.hackhub.application.dto.command.ViewHackathonRankingCommand;
import it.unicam.cs.ids.hackhub.application.dto.result.RankingEntryResult;
import it.unicam.cs.ids.hackhub.application.exception.EvaluationsIncompleteException;
import it.unicam.cs.ids.hackhub.application.exception.HackathonNotFoundException;
import it.unicam.cs.ids.hackhub.application.exception.OrganizerNotAuthorizedException;
import it.unicam.cs.ids.hackhub.application.exception.RankingNotAvailableException;
import it.unicam.cs.ids.hackhub.application.port.in.ViewHackathonRankingUseCase;
import it.unicam.cs.ids.hackhub.application.port.out.HackathonRepository;
import it.unicam.cs.ids.hackhub.domain.enums.StaffRole;
import it.unicam.cs.ids.hackhub.domain.valueobject.ids.HackathonId;
import it.unicam.cs.ids.hackhub.domain.valueobject.ids.UserId;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Objects;

/** Returns the ranking saved when the evaluation phase was completed. */
@Service
public class ViewHackathonRankingService implements ViewHackathonRankingUseCase {
    private final HackathonRepository hackathonRepository;

    public ViewHackathonRankingService(HackathonRepository hackathonRepository) {
        this.hackathonRepository = Objects.requireNonNull(hackathonRepository);
    }

    @Override
    public List<RankingEntryResult> view(ViewHackathonRankingCommand command) {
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
        if (!hackathon.isEvaluationCompleted()) {
            throw new EvaluationsIncompleteException(
                    "The evaluation phase for this hackathon is not yet completed");
        }
        if (hackathon.ranking().isEmpty()) {
            throw new RankingNotAvailableException();
        }

        return hackathon.ranking().stream()
                .map(entry -> new RankingEntryResult(entry.teamId().value(), entry.score()))
                .toList();
    }
}
