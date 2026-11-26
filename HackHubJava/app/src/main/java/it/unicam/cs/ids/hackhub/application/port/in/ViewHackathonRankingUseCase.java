package it.unicam.cs.ids.hackhub.application.port.in;

import it.unicam.cs.ids.hackhub.application.dto.command.ViewHackathonRankingCommand;
import it.unicam.cs.ids.hackhub.application.dto.result.RankingEntryResult;

import java.util.List;

public interface ViewHackathonRankingUseCase {
    List<RankingEntryResult> view(ViewHackathonRankingCommand command);
}
