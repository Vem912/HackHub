package it.unicam.cs.ids.hackhub.application.dto.command;

import it.unicam.cs.ids.hackhub.domain.valueobject.ids.HackathonId;
import it.unicam.cs.ids.hackhub.domain.valueobject.ids.TeamId;
import it.unicam.cs.ids.hackhub.domain.valueobject.ids.UserId;

public record OpenTicketCommand(
        UserId userId,
        TeamId teamId,
        HackathonId hackathonId,
        String subject,
        String message
) {
}
