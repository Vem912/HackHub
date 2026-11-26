package it.unicam.cs.ids.hackhub.application.service.utils;

import it.unicam.cs.ids.hackhub.domain.entity.Evaluation;
import it.unicam.cs.ids.hackhub.domain.entity.Submission;
import it.unicam.cs.ids.hackhub.domain.valueobject.RankingEntry;

import java.util.List;
import java.util.Objects;
import java.util.stream.Collectors;

/** Builds the ordered team ranking from the completed submission evaluations. */
public class RankingCalculator {

    public List<RankingEntry> calculate(
            List<Submission> submissions,
            List<Evaluation> evaluations
    ) {
        Objects.requireNonNull(submissions, "submissions cannot be null");
        Objects.requireNonNull(evaluations, "evaluations cannot be null");

        var teamBySubmissionId = submissions.stream()
                .collect(Collectors.toMap(Submission::id, Submission::teamId));

        return evaluations.stream()
                .map(evaluation -> new RankingEntry(
                        teamBySubmissionId.get(evaluation.submissionId()),
                        evaluation.score()))
                .sorted((first, second) -> second.score().compareTo(first.score()))
                .toList();
    }
}
