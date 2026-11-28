package it.unicam.cs.ids.hackhub.presentation.dto.request;

import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

public record AddTicketMessageRequest(
        @NotNull @Size(min = 1, max = 1000) String message
        ) {
}
