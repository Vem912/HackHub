package it.unicam.cs.ids.hackhub.application.service;

import it.unicam.cs.ids.hackhub.application.port.out.HackathonRepository;
import it.unicam.cs.ids.hackhub.domain.enums.HackathonState;
import it.unicam.cs.ids.hackhub.domain.entity.Hackathon;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.time.Clock;
import java.time.LocalDateTime;
import java.util.Objects;

/** Advances hackathons to the lifecycle state required by their schedule. */
@Service
public class AdvanceHackathonStateService {
    private final HackathonRepository hackathonRepository;
    private final Clock clock;

    @Autowired
    public AdvanceHackathonStateService(HackathonRepository hackathonRepository) {
        this(hackathonRepository, Clock.systemDefaultZone());
    }

    public AdvanceHackathonStateService(
            HackathonRepository hackathonRepository,
            Clock clock
    ) {
        this.hackathonRepository = Objects.requireNonNull(hackathonRepository);
        this.clock = Objects.requireNonNull(clock);
    }

    public void advanceStates() {
        var now = LocalDateTime.now(clock);
        hackathonRepository.findAll().forEach(hackathon -> advance(hackathon, now));
    }

    private void advance(Hackathon hackathon, LocalDateTime now) {
        var stateChanged = false;
        if (hackathon.state() == HackathonState.REGISTRATION_OPEN
                && !now.isBefore(hackathon.timeConstraints().hackathonStart())) {
            hackathon.changeState(HackathonState.IN_PROGRESS);
            stateChanged = true;
        }

        if (hackathon.state() == HackathonState.IN_PROGRESS
                && !now.isBefore(hackathon.timeConstraints().hackathonEnd())) {
            hackathon.changeState(HackathonState.UNDER_EVALUATION);
            stateChanged = true;
        }

        if (stateChanged) {
            hackathonRepository.save(hackathon);
        }
    }
}
