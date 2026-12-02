package it.unicam.cs.ids.hackhub.domain.entity;

import it.unicam.cs.ids.hackhub.domain.valueobject.EmailAddress;
import it.unicam.cs.ids.hackhub.domain.valueobject.PaymentDetails;
import it.unicam.cs.ids.hackhub.domain.valueobject.ids.UserId;
import org.junit.Test;

import java.util.List;
import java.util.UUID;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertThrows;

public class TeamTest {
    @Test
    public void createsTeamWithCreatorAsItsOnlyMember() {
        UserId creatorId = new UserId(UUID.randomUUID());
        PaymentDetails paymentDetails = new PaymentDetails("IBAN: example");
        EmailAddress emailAddress = new EmailAddress("user@example.com");

        Team team = Team.create("Team name", creatorId, paymentDetails, emailAddress);

        assertNotNull(team.id());
        assertEquals("Team name", team.name());
        assertEquals(List.of(creatorId), team.members());
        assertEquals(paymentDetails, team.paymentDetails());
        assertEquals(emailAddress, team.emailAddress());
    }

    @Test
    public void allowsPaymentDetailsToBeChanged() {
        Team team = Team.create(
                "Team name",
                new UserId(UUID.randomUUID()),
                new PaymentDetails("Initial details"),
                new EmailAddress("user@example.com"));
        PaymentDetails updatedDetails = new PaymentDetails("Updated details");

        team.changePaymentDetails(updatedDetails);

        assertEquals(updatedDetails, team.paymentDetails());
    }

    @Test
    public void rejectsBlankName() {
        assertThrows(IllegalArgumentException.class, () -> Team.create(
                " ",
                new UserId(UUID.randomUUID()),
                new PaymentDetails("Payment details"),
                new EmailAddress("user@example.com")));
    }
}
