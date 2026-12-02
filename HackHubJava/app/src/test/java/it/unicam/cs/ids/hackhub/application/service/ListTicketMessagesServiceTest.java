package it.unicam.cs.ids.hackhub.application.service;

import it.unicam.cs.ids.hackhub.application.dto.command.ticketing.ListTicketMessagesCommand;
import it.unicam.cs.ids.hackhub.application.exception.TicketAccessDeniedException;
import it.unicam.cs.ids.hackhub.application.exception.TicketNotFoundException;
import it.unicam.cs.ids.hackhub.domain.entity.Hackathon;
import it.unicam.cs.ids.hackhub.domain.entity.Team;
import it.unicam.cs.ids.hackhub.domain.entity.Ticket;
import it.unicam.cs.ids.hackhub.domain.enums.HackathonState;
import it.unicam.cs.ids.hackhub.domain.enums.StaffRole;
import it.unicam.cs.ids.hackhub.domain.valueobject.StaffAssignment;
import it.unicam.cs.ids.hackhub.domain.valueobject.ids.TicketId;
import it.unicam.cs.ids.hackhub.domain.valueobject.ids.UserId;
import it.unicam.cs.ids.hackhub.infrastructure.persistence.InMemoryHackathonRepository;
import it.unicam.cs.ids.hackhub.infrastructure.persistence.InMemoryTeamHackathonRegistrationRepository;
import it.unicam.cs.ids.hackhub.infrastructure.persistence.InMemoryTeamRepository;
import it.unicam.cs.ids.hackhub.infrastructure.persistence.InMemoryTicketsRepository;
import it.unicam.cs.ids.hackhub.support.TestDataFactory;
import org.junit.Test;

import java.util.List;
import java.util.UUID;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertThrows;

public class ListTicketMessagesServiceTest {

    @Test
    public void listsMessagesForRegisteredTeamMember() {
        var member = TestDataFactory.userId();
        var fixture = fixture(member, List.of());

        var result = fixture.service().listTicketMessages(command(fixture.ticket().id(), member));

        assertEquals(1, result.size());
        assertEquals(member, result.get(0).senderId());
        assertEquals("Initial message", result.get(0).content());
    }

    @Test
    public void listsMessagesForHackathonMentor() {
        var member = TestDataFactory.userId();
        var mentor = TestDataFactory.userId();
        var fixture = fixture(member, List.of(new StaffAssignment(mentor, StaffRole.MENTOR)));

        var result = fixture.service().listTicketMessages(command(fixture.ticket().id(), mentor));

        assertEquals(1, result.size());
        assertEquals("Initial message", result.get(0).content());
    }

    @Test
    public void deniesUserWhoIsNeitherTeamMemberNorMentor() {
        var member = TestDataFactory.userId();
        var outsider = TestDataFactory.userId();
        var fixture = fixture(member, List.of());

        assertThrows(TicketAccessDeniedException.class,
                () -> fixture.service().listTicketMessages(command(fixture.ticket().id(), outsider)));
    }

    @Test
    public void deniesTeamMemberWhenTeamIsNotRegistered() {
        var member = TestDataFactory.userId();
        var fixture = fixture(member, List.of(), false);

        assertThrows(TicketAccessDeniedException.class,
                () -> fixture.service().listTicketMessages(command(fixture.ticket().id(), member)));
    }

    @Test
    public void reportsMissingTicket() {
        var fixture = fixture(TestDataFactory.userId(), List.of());

        assertThrows(TicketNotFoundException.class,
                () -> fixture.service().listTicketMessages(
                        command(new TicketId(UUID.randomUUID()), TestDataFactory.userId())));
    }

    private static Fixture fixture(UserId member, List<StaffAssignment> staff) {
        return fixture(member, staff, true);
    }

    private static Fixture fixture(UserId member, List<StaffAssignment> staff, boolean registerTeam) {
        var team = TestDataFactory.team(member);
        var hackathon = TestDataFactory.hackathon(4, HackathonState.REGISTRATION_OPEN, staff);
        var ticket = Ticket.open(
                member,
                team.id(),
                hackathon.id(),
                "Help",
                "Initial message",
                TestDataFactory.HACKATHON_START);

        var tickets = new InMemoryTicketsRepository();
        tickets.save(ticket);

        var hackathons = new InMemoryHackathonRepository();
        hackathons.save(hackathon);

        var teams = new InMemoryTeamRepository();
        teams.saveIfMembersAvailable(team);

        var registrations = new InMemoryTeamHackathonRegistrationRepository();
        if (registerTeam) {
            registrations.registerIfAvailable(team.id(), hackathon);
        }

        return new Fixture(
                ticket,
                new ListTicketMessagesService(tickets, hackathons, teams, registrations));
    }

    private static ListTicketMessagesCommand command(TicketId ticketId, UserId userId) {
        return new ListTicketMessagesCommand(ticketId, userId);
    }

    private record Fixture(Ticket ticket, ListTicketMessagesService service) {
    }
}
