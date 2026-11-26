package it.unicam.cs.ids.hackhub.application.port.out;

import it.unicam.cs.ids.hackhub.domain.entity.Hackathon;
import it.unicam.cs.ids.hackhub.domain.valueobject.ids.HackathonId;

import java.util.Optional;
import java.util.List;

/** Outbound persistence port used by the application to store hackathons. */
public interface HackathonRepository {
    /** Stores the supplied hackathon. */
    void save(Hackathon hackathon);

    Optional<Hackathon> findById(HackathonId hackathonId);

    List<Hackathon> findAll();
}
