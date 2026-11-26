package it.unicam.cs.ids.hackhub.presentation.dto.request;

import jakarta.validation.constraints.NotNull;

import java.util.UUID;

/** HTTP payload for concluding a hackathon. */
public record ConcludeHackathonRequest(
        @NotNull UUID organizerId
) {
}
