package it.unicam.cs.ids.hackhub.application.dto.command.ticketing;

import it.unicam.cs.ids.hackhub.domain.valueobject.ids.HackathonId;
import it.unicam.cs.ids.hackhub.domain.valueobject.ids.TeamId;
import it.unicam.cs.ids.hackhub.domain.valueobject.ids.UserId;

public record ListTeamTicketsCommand(
        HackathonId hackathonId,
        TeamId teamId,
        UserId teamMemberId
) {
}
