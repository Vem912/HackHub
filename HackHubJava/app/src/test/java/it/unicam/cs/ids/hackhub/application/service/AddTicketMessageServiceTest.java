package it.unicam.cs.ids.hackhub.application.service;

import it.unicam.cs.ids.hackhub.application.dto.command.ticketing.AddTicketMessageCommand;
import it.unicam.cs.ids.hackhub.application.exception.HackathonNotFoundException;
import it.unicam.cs.ids.hackhub.application.exception.TeamNotFoundException;
import it.unicam.cs.ids.hackhub.application.exception.TicketAccessDeniedException;
import it.unicam.cs.ids.hackhub.application.exception.TicketNotAssociatedWithHackathonException;
import it.unicam.cs.ids.hackhub.application.exception.TicketNotFoundException;
import it.unicam.cs.ids.hackhub.application.exception.TicketNotOpenException;
import it.unicam.cs.ids.hackhub.application.service.ticketing.AddTicketMessageService;
import it.unicam.cs.ids.hackhub.domain.entity.Hackathon;
import it.unicam.cs.ids.hackhub.domain.entity.Team;
import it.unicam.cs.ids.hackhub.domain.entity.Ticket;
import it.unicam.cs.ids.hackhub.domain.enums.HackathonState;
import it.unicam.cs.ids.hackhub.domain.enums.StaffRole;
import it.unicam.cs.ids.hackhub.domain.enums.TicketMessageAuthor;
import it.unicam.cs.ids.hackhub.domain.enums.TicketState;
import it.unicam.cs.ids.hackhub.domain.valueobject.StaffAssignment;
import it.unicam.cs.ids.hackhub.domain.valueobject.ids.HackathonId;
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
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertThrows;

public class AddTicketMessageServiceTest {

    @Test
    public void addsMessageFromRegisteredRequesterTeamMember() {
        var sender = TestDataFactory.userId();
        var fixture = fixture(sender, List.of(), true, true, TicketState.IN_PROGRESS);

        var result = fixture.service().addTicketMessage(command(fixture, sender, "Team reply"));

        assertEquals(sender, result.senderId());
        assertEquals(TicketMessageAuthor.TEAM, result.authorType());
        assertEquals("Team reply", result.content());
        assertNotNull(result.timestamp());
        assertEquals(2, fixture.ticket().messages().size());
        assertEquals(result.messageId(), fixture.ticket().messages().getLast().id());
    }

    @Test
    public void addsMessageFromMentorAssignedToHackathonAndTicket() {
        var requester = TestDataFactory.userId();
        var mentor = TestDataFactory.userId();
        var fixture = fixture(
                requester,
                List.of(new StaffAssignment(mentor, StaffRole.MENTOR)),
                true,
                true,
                TicketState.IN_PROGRESS,
                mentor);

        var result = fixture.service().addTicketMessage(command(fixture, mentor, "Mentor reply"));

        assertEquals(mentor, result.senderId());
        assertEquals(TicketMessageAuthor.MENTOR, result.authorType());
        assertEquals("Mentor reply", result.content());
        assertEquals(2, fixture.ticket().messages().size());
        assertEquals(result.messageId(), fixture.ticket().messages().getLast().id());
    }

    @Test
    public void deniesMentorWhoIsNotAssignedToTicket() {
        var requester = TestDataFactory.userId();
        var assignedMentor = TestDataFactory.userId();
        var otherMentor = TestDataFactory.userId();
        var fixture = fixture(
                requester,
                List.of(new StaffAssignment(assignedMentor, StaffRole.MENTOR),
                        new StaffAssignment(otherMentor, StaffRole.MENTOR)),
                true,
                true,
                TicketState.IN_PROGRESS,
                assignedMentor);

        assertThrows(TicketAccessDeniedException.class,
                () -> fixture.service().addTicketMessage(command(fixture, otherMentor, "Unauthorized reply")));

        assertEquals(1, fixture.ticket().messages().size());
    }

    @Test
    public void deniesUserWhoIsNeitherAssignedMentorNorRequesterTeamMember() {
        var requester = TestDataFactory.userId();
        var outsider = TestDataFactory.userId();
        var fixture = fixture(requester, List.of(), true, true, TicketState.IN_PROGRESS);

        assertThrows(TicketAccessDeniedException.class,
                () -> fixture.service().addTicketMessage(command(fixture, outsider, "Unauthorized reply")));

        assertEquals(1, fixture.ticket().messages().size());
    }

    @Test
    public void deniesHackathonStaffWhoIsNotAMentor() {
        var requester = TestDataFactory.userId();
        var judge = TestDataFactory.userId();
        var fixture = fixture(
                requester,
                List.of(new StaffAssignment(judge, StaffRole.JUDGE)),
                true,
                true,
                TicketState.IN_PROGRESS);

        assertThrows(TicketAccessDeniedException.class,
                () -> fixture.service().addTicketMessage(command(fixture, judge, "Unauthorized reply")));

        assertEquals(1, fixture.ticket().messages().size());
    }

    @Test
    public void deniesRequesterTeamMemberWhenTeamIsNotRegistered() {
        var requester = TestDataFactory.userId();
        var fixture = fixture(requester, List.of(), false, true, TicketState.IN_PROGRESS);

        assertThrows(TicketAccessDeniedException.class,
                () -> fixture.service().addTicketMessage(command(fixture, requester, "Unregistered reply")));

        assertEquals(1, fixture.ticket().messages().size());
    }

    @Test
    public void deniesMemberOfDifferentTeam() {
        var requester = TestDataFactory.userId();
        var otherMember = TestDataFactory.userId();
        var fixture = fixture(requester, List.of(), true, true, TicketState.IN_PROGRESS);
        Team otherTeam = TestDataFactory.team(otherMember);
        fixture.teams().saveIfMembersAvailable(otherTeam);

        assertThrows(TicketAccessDeniedException.class,
                () -> fixture.service().addTicketMessage(command(fixture, otherMember, "Other team reply")));

        assertEquals(1, fixture.ticket().messages().size());
    }

    @Test
    public void reportsMissingTicket() {
        var requester = TestDataFactory.userId();
        var fixture = fixture(requester, List.of(), true, true, TicketState.IN_PROGRESS);
        var command = new AddTicketMessageCommand(
                fixture.hackathon().id(),
                new TicketId(UUID.randomUUID()),
                requester,
                "Reply");

        assertThrows(TicketNotFoundException.class, () -> fixture.service().addTicketMessage(command));
    }

    @Test
    public void reportsTicketAssociatedWithDifferentHackathon() {
        var requester = TestDataFactory.userId();
        var fixture = fixture(requester, List.of(), true, true, TicketState.IN_PROGRESS);
        var command = new AddTicketMessageCommand(
                HackathonId.generate(),
                fixture.ticket().id(),
                requester,
                "Reply");

        assertThrows(TicketNotAssociatedWithHackathonException.class,
                () -> fixture.service().addTicketMessage(command));
        assertEquals(1, fixture.ticket().messages().size());
    }

    @Test
    public void reportsMissingHackathon() {
        var requester = TestDataFactory.userId();
        var fixture = fixture(requester, List.of(), true, true, TicketState.IN_PROGRESS, null, false);

        assertThrows(HackathonNotFoundException.class,
                () -> fixture.service().addTicketMessage(command(fixture, requester, "Reply")));
        assertEquals(1, fixture.ticket().messages().size());
    }

    @Test
    public void reportsMissingRequesterTeam() {
        var requester = TestDataFactory.userId();
        var fixture = fixture(requester, List.of(), true, false, TicketState.IN_PROGRESS);

        assertThrows(TeamNotFoundException.class,
                () -> fixture.service().addTicketMessage(command(fixture, requester, "Reply")));
        assertEquals(1, fixture.ticket().messages().size());
    }

    @Test
    public void rejectsMessageWhenTicketIsOpen() {
        var requester = TestDataFactory.userId();
        var fixture = fixture(requester, List.of(), true, true, TicketState.OPEN);

        assertThrows(TicketNotOpenException.class,
                () -> fixture.service().addTicketMessage(command(fixture, requester, "Reply")));
        assertEquals(1, fixture.ticket().messages().size());
    }

    @Test
    public void rejectsMessageWhenTicketIsClosed() {
        var requester = TestDataFactory.userId();
        var assignedMentor = TestDataFactory.userId();
        var fixture = fixture(
                requester,
                List.of(),
                true,
                true,
                TicketState.CLOSED,
                assignedMentor);

        assertThrows(TicketNotOpenException.class,
                () -> fixture.service().addTicketMessage(command(fixture, requester, "Reply")));
        assertEquals(1, fixture.ticket().messages().size());
    }

    @Test
    public void rejectsBlankMessageWithoutChangingTicket() {
        var requester = TestDataFactory.userId();
        var fixture = fixture(requester, List.of(), true, true, TicketState.IN_PROGRESS);

        assertThrows(IllegalArgumentException.class,
                () -> fixture.service().addTicketMessage(command(fixture, requester, "  ")));
        assertEquals(1, fixture.ticket().messages().size());
    }

    private static AddTicketMessageCommand command(Fixture fixture, UserId sender, String text) {
        return new AddTicketMessageCommand(fixture.hackathon().id(), fixture.ticket().id(), sender, text);
    }

    private static Fixture fixture(
            UserId requester,
            List<StaffAssignment> staff,
            boolean registerTeam,
            boolean saveTeam,
            TicketState ticketState
    ) {
        return fixture(requester, staff, registerTeam, saveTeam, ticketState, null);
    }

    private static Fixture fixture(
            UserId requester,
            List<StaffAssignment> staff,
            boolean registerTeam,
            boolean saveTeam,
            TicketState ticketState,
            UserId assignedMentor
    ) {
        return fixture(requester, staff, registerTeam, saveTeam, ticketState, assignedMentor, true);
    }

    private static Fixture fixture(
            UserId requester,
            List<StaffAssignment> staff,
            boolean registerTeam,
            boolean saveTeam,
            TicketState ticketState,
            UserId assignedMentor,
            boolean saveHackathon
    ) {
        var team = TestDataFactory.team(requester);
        var hackathon = TestDataFactory.hackathon(4, HackathonState.IN_PROGRESS, staff);
        var ticket = Ticket.open(
                requester,
                team.id(),
                hackathon.id(),
                "Help",
                "Initial message",
                TestDataFactory.HACKATHON_START);
        if (ticketState != TicketState.OPEN) {
            ticket.takeInCharge(assignedMentor == null ? TestDataFactory.userId() : assignedMentor);
        }
        if (ticketState == TicketState.CLOSED) {
            ticket.close();
        }

        var tickets = new InMemoryTicketsRepository();
        tickets.save(ticket);

        var hackathons = new InMemoryHackathonRepository();
        if (saveHackathon) {
            hackathons.save(hackathon);
        }

        var teams = new InMemoryTeamRepository();
        if (saveTeam) {
            teams.saveIfMembersAvailable(team);
        }

        var registrations = new InMemoryTeamHackathonRegistrationRepository();
        if (registerTeam) {
            registrations.registerIfAvailable(team.id(), hackathon);
        }

        return new Fixture(
                ticket,
                team,
                hackathon,
                teams,
                new AddTicketMessageService(tickets, hackathons, teams, registrations));
    }

    private record Fixture(
            Ticket ticket,
            Team team,
            Hackathon hackathon,
            InMemoryTeamRepository teams,
            AddTicketMessageService service
    ) {
    }
}
