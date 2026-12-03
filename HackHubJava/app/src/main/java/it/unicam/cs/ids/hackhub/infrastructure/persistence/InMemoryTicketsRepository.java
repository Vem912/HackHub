package it.unicam.cs.ids.hackhub.infrastructure.persistence;

import it.unicam.cs.ids.hackhub.application.port.out.TicketsRepository;
import it.unicam.cs.ids.hackhub.domain.entity.Ticket;
import it.unicam.cs.ids.hackhub.domain.enums.TicketState;
import it.unicam.cs.ids.hackhub.domain.valueobject.ids.HackathonId;
import it.unicam.cs.ids.hackhub.domain.valueobject.ids.TeamId;
import it.unicam.cs.ids.hackhub.domain.valueobject.ids.TicketId;
import it.unicam.cs.ids.hackhub.domain.valueobject.ids.UserId;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Objects;
import java.util.Optional;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.atomic.AtomicBoolean;

@Repository
public class InMemoryTicketsRepository implements TicketsRepository {
    private final ConcurrentHashMap<TicketId, Ticket> tickets = new ConcurrentHashMap<>();


    @Override
    public void save(Ticket ticket) {
        tickets.put(ticket.id(), ticket);
    }

    @Override
    public Optional<Ticket> findById(TicketId ticketId) {
        return Optional.ofNullable(tickets.get(ticketId));
    }

    @Override
    public List<Ticket> findAllByHackathonId(HackathonId hackathonId) {
        return tickets.values().stream()
                .filter(ticket -> ticket.hackathonId().equals(hackathonId))
                .toList();
    }

    @Override
    public List<Ticket> findByTeamAndHackathonId(TeamId requesterId, HackathonId hackathonId) {
        return tickets.values().stream()
                .filter(ticket -> ticket.requesterId().equals(requesterId) && ticket.hackathonId().equals(hackathonId))
                .toList();
    }
}
