package it.unicam.cs.ids.hackhub.application.port.out;

import it.unicam.cs.ids.hackhub.domain.entity.Ticket;
import it.unicam.cs.ids.hackhub.domain.valueobject.ids.HackathonId;
import it.unicam.cs.ids.hackhub.domain.valueobject.ids.TeamId;
import it.unicam.cs.ids.hackhub.domain.valueobject.ids.TicketId;
import it.unicam.cs.ids.hackhub.domain.valueobject.ids.UserId;

import java.util.List;
import java.util.Optional;

public interface TicketsRepository {

    void save(Ticket ticket);

    Optional<Ticket> findById(TicketId ticketId);

    List<Ticket> findAllByHackathonId(HackathonId hackathonId);

    List<Ticket> findByTeamAndHackathonId(TeamId requesterId, HackathonId hackathonId);
}
