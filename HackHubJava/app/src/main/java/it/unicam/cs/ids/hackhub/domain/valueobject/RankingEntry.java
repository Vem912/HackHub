package it.unicam.cs.ids.hackhub.domain.valueobject;

import it.unicam.cs.ids.hackhub.domain.valueobject.ids.TeamId;

import java.math.BigDecimal;
import java.util.Objects;

public record RankingEntry(TeamId teamId, BigDecimal score) {
    public RankingEntry {
        Objects.requireNonNull(teamId, "teamId cannot be null");
        Objects.requireNonNull(score, "score cannot be null");
    }
}
