package it.unicam.cs.ids.hackhub.infrastructure.scheduling;

import it.unicam.cs.ids.hackhub.application.service.AdvanceHackathonStateService;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

import java.util.Objects;

/** Timer that advances hackathons according to their configured time constraints. */
@Component
public class HackathonStateScheduler {
    private final AdvanceHackathonStateService advanceHackathonStateService;

    public HackathonStateScheduler(AdvanceHackathonStateService advanceHackathonStateService) {
        this.advanceHackathonStateService = Objects.requireNonNull(advanceHackathonStateService);
    }

    @Scheduled(fixedDelayString = "${hackhub.lifecycle.fixed-delay-ms:60000}")
    public void advanceHackathonStates() {
        advanceHackathonStateService.advanceStates();
    }
}
