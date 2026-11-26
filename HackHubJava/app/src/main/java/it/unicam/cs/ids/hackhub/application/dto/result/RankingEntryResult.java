package it.unicam.cs.ids.hackhub.application.dto.result;

import java.math.BigDecimal;
import java.util.UUID;

/** Ranking entry exposed by the application layer. */
public record RankingEntryResult(
        UUID teamId,
        BigDecimal score
) {
}
