package it.unicam.cs.ids.hackhub.domain.entity;

import it.unicam.cs.ids.hackhub.domain.valueobject.RankingEntry;
import it.unicam.cs.ids.hackhub.domain.valueobject.ids.TeamId;
import jakarta.validation.constraints.NotNull;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Map;
/*
    * Represents the ranking of teams in a hackathon based on their scores.
    * for the moment the ranking is not used in the application, but it is a good idea to have it for future use.
    * the ranking is implemented as a list of RankingEntry in the Hackathon class, which contains the team id and the score.
 */
public final class Ranking {
    private final List<RankingEntry> entries;

    private Ranking(List<RankingEntry> sortedEntries) {
        this.entries = sortedEntries;
    }

    public static Ranking of(List<RankingEntry> entries) {
        List<RankingEntry> sorted = entries.stream()
                .sorted(Comparator.comparing(RankingEntry::score).reversed())
                .toList();
        checkNoTies(sorted);
        return new Ranking(sorted);
    }

    public static Ranking of(Map<TeamId, BigDecimal> scores) {
        return of(scores.entrySet().stream()
                .map(e -> new RankingEntry(e.getKey(), e.getValue()))
                .toList());
    }

    private static void checkNoTies(List<RankingEntry> sorted) {
        List<TiedScores> ties = new ArrayList<>();
        for (int i = 1; i < sorted.size(); i++) {
            RankingEntry prev = sorted.get(i - 1);
            RankingEntry curr = sorted.get(i);
            if (prev.score().compareTo(curr.score()) == 0) {
                ties.add(new TiedScores(prev.teamId(), curr.teamId(), curr.score()));
            }
        }
        //if (!ties.isEmpty()) throw new TiedScoresException(ties);
    }

    public List<RankingEntry> getEntries() { return entries; }

    private record TiedScores(TeamId team1, TeamId team2, BigDecimal score) { }
}
