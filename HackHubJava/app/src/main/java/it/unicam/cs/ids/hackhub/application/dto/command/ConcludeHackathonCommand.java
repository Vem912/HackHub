package it.unicam.cs.ids.hackhub.application.dto.command;

import java.util.UUID;

/** Input for concluding a hackathon with the first ranked team. */
public record ConcludeHackathonCommand(
        UUID hackathonId,
        UUID organizerId
) {
}
