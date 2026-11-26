package it.unicam.cs.ids.hackhub.application.dto.command;

import java.util.UUID;

/** Input for paying the winner's hackathon prize. */
public record PayHackathonPrizeCommand(
        UUID hackathonId,
        UUID organizerId
) {
}
