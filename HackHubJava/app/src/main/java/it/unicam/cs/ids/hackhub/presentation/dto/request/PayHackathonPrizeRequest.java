package it.unicam.cs.ids.hackhub.presentation.dto.request;

import jakarta.validation.constraints.NotNull;

import java.util.UUID;

/** HTTP payload for paying a hackathon prize. */
public record PayHackathonPrizeRequest(
        @NotNull UUID organizerId
) {
}
