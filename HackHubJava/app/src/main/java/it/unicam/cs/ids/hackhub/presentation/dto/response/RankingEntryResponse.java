package it.unicam.cs.ids.hackhub.presentation.dto.response;

import java.math.BigDecimal;
import java.util.UUID;

/** HTTP representation of a hackathon ranking entry. */
public record RankingEntryResponse(
        UUID teamId,
        BigDecimal score
) {
}
