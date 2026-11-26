package it.unicam.cs.ids.hackhub.application.port.in;

import it.unicam.cs.ids.hackhub.application.dto.command.ConcludeHackathonCommand;

public interface ConcludeHackathonUseCase {
    void conclude(ConcludeHackathonCommand command);
}
