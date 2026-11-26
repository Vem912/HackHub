package it.unicam.cs.ids.hackhub.application.service;

import it.unicam.cs.ids.hackhub.application.dto.command.PayHackathonPrizeCommand;
import it.unicam.cs.ids.hackhub.application.dto.payment.PrizePaymentResult;
import it.unicam.cs.ids.hackhub.application.exception.PrizeAlreadyPaidException;
import it.unicam.cs.ids.hackhub.application.port.out.PaymentGateway;
import it.unicam.cs.ids.hackhub.domain.enums.HackathonState;
import it.unicam.cs.ids.hackhub.domain.valueobject.RankingEntry;
import it.unicam.cs.ids.hackhub.infrastructure.persistence.InMemoryHackathonRepository;
import it.unicam.cs.ids.hackhub.infrastructure.persistence.InMemoryTeamRepository;
import it.unicam.cs.ids.hackhub.support.TestDataFactory;
import org.junit.Test;

import java.math.BigDecimal;
import java.util.List;
import java.util.concurrent.atomic.AtomicInteger;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertThrows;

public class PayHackathonPrizeServiceTest {
    @Test
    public void paysPendingPrizeAndMarksItPaid() {
        var organizer = TestDataFactory.userId();
        var team = TestDataFactory.team(TestDataFactory.userId());
        var hackathon = TestDataFactory.hackathon(
                3, HackathonState.UNDER_EVALUATION,
                List.of(new it.unicam.cs.ids.hackhub.domain.valueobject.StaffAssignment(
                        organizer, it.unicam.cs.ids.hackhub.domain.enums.StaffRole.ORGANIZER)));
        hackathon.completeEvaluation(List.of(new RankingEntry(team.id(), BigDecimal.TEN)));
        hackathon.concludeWithWinner(team.id());

        var hackathons = new InMemoryHackathonRepository();
        hackathons.save(hackathon);
        var teams = new InMemoryTeamRepository();
        teams.saveIfMembersAvailable(team);
        var calls = new AtomicInteger();
        PaymentGateway gateway = request -> {
            calls.incrementAndGet();
            return new PrizePaymentResult("payment-1");
        };

        new PayHackathonPrizeService(hackathons, teams, gateway).pay(
                new PayHackathonPrizeCommand(hackathon.id().value(), organizer.value()));

        assertEquals(it.unicam.cs.ids.hackhub.domain.enums.PrizePaymentStatus.PAID,
                hackathon.prizePaymentStatus());
        assertEquals(1, calls.get());
    }

    @Test
    public void rejectsPaymentWhenAlreadyPaid() {
        var organizer = TestDataFactory.userId();
        var team = TestDataFactory.team(TestDataFactory.userId());
        var hackathon = TestDataFactory.hackathon(
                3, HackathonState.UNDER_EVALUATION,
                List.of(new it.unicam.cs.ids.hackhub.domain.valueobject.StaffAssignment(
                        organizer, it.unicam.cs.ids.hackhub.domain.enums.StaffRole.ORGANIZER)));
        hackathon.completeEvaluation(List.of(new RankingEntry(team.id(), BigDecimal.TEN)));
        hackathon.concludeWithWinner(team.id());
        hackathon.markPrizePaid();

        var teams = new InMemoryTeamRepository();
        teams.saveIfMembersAvailable(team);

        assertThrows(PrizeAlreadyPaidException.class, () ->
                new PayHackathonPrizeService(
                        repository(hackathon), teams, request -> new PrizePaymentResult("unused"))
                        .pay(new PayHackathonPrizeCommand(
                                hackathon.id().value(), organizer.value())));
    }

    private static InMemoryHackathonRepository repository(
            it.unicam.cs.ids.hackhub.domain.entity.Hackathon hackathon) {
        var repository = new InMemoryHackathonRepository();
        repository.save(hackathon);
        return repository;
    }
}
