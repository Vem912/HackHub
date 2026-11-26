package it.unicam.cs.ids.hackhub.application.service;

import it.unicam.cs.ids.hackhub.domain.enums.HackathonState;
import it.unicam.cs.ids.hackhub.infrastructure.persistence.InMemoryHackathonRepository;
import it.unicam.cs.ids.hackhub.support.TestDataFactory;
import org.junit.Test;

import java.time.LocalDateTime;
import java.util.List;

import static org.junit.Assert.assertEquals;

public class AdvanceHackathonStateServiceTest {
    @Test
    public void advancesRegistrationToInProgressAtStart() {
        var hackathon = TestDataFactory.hackathon(
                3, HackathonState.REGISTRATION_OPEN, List.of());
        var repository = new InMemoryHackathonRepository();
        repository.save(hackathon);

        new AdvanceHackathonStateService(
                repository, TestDataFactory.fixedClock(TestDataFactory.HACKATHON_START))
                .advanceStates();

        assertEquals(HackathonState.IN_PROGRESS, hackathon.state());
    }

    @Test
    public void advancesInProgressToEvaluationAtEnd() {
        var hackathon = TestDataFactory.hackathon(
                3, HackathonState.IN_PROGRESS, List.of());
        var repository = new InMemoryHackathonRepository();
        repository.save(hackathon);

        new AdvanceHackathonStateService(
                repository,
                TestDataFactory.fixedClock(TestDataFactory.HACKATHON_START.plusDays(1)))
                .advanceStates();

        assertEquals(HackathonState.UNDER_EVALUATION, hackathon.state());
    }
}
