package it.unicam.cs.ids.hackhub.application.port.in;

import it.unicam.cs.ids.hackhub.application.dto.command.PayHackathonPrizeCommand;

public interface PayHackathonPrizeUseCase {
    void pay(PayHackathonPrizeCommand command);
}
