package it.unicam.cs.ids.hackhub.presentation.dto.request;

import jakarta.validation.constraints.NotBlank;

public record OpenTicketRequest(
        @NotBlank String subject,
        @NotBlank String message
) {
}
