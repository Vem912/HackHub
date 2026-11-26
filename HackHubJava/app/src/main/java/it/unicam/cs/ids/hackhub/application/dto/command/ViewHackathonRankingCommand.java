package it.unicam.cs.ids.hackhub.application.dto.command;

import java.util.UUID;

/** Input for viewing the ranking of a hackathon. */
public record ViewHackathonRankingCommand(
        UUID hackathonId,
        UUID organizerId
) {
}
