package it.unicam.cs.ids.hackhub.presentation.controller;

import it.unicam.cs.ids.hackhub.application.dto.command.ViewHackathonRankingCommand;
import it.unicam.cs.ids.hackhub.application.port.in.ViewHackathonRankingUseCase;
import it.unicam.cs.ids.hackhub.presentation.dto.response.RankingEntryResponse;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Objects;
import java.util.UUID;

/** HTTP adapter for viewing and confirming the hackathon ranking. */
@RestController
@RequestMapping("/hackathons/{hackathonId}")
public class HackathonRankingController {
    private final ViewHackathonRankingUseCase viewRankingUseCase;

    public HackathonRankingController(ViewHackathonRankingUseCase viewRankingUseCase) {
        this.viewRankingUseCase = Objects.requireNonNull(viewRankingUseCase);
    }

    @GetMapping("/ranking")
    public List<RankingEntryResponse> viewRanking(
            @PathVariable UUID hackathonId,
            @RequestParam UUID organizerId
    ) {
        return viewRankingUseCase.view(new ViewHackathonRankingCommand(hackathonId, organizerId))
                .stream()
                .map(entry -> new RankingEntryResponse(entry.teamId(), entry.score()))
                .toList();
    }

}
