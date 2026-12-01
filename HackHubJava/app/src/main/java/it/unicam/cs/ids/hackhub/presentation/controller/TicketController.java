package it.unicam.cs.ids.hackhub.presentation.controller;

import it.unicam.cs.ids.hackhub.application.dto.command.OpenTicketCommand;
import it.unicam.cs.ids.hackhub.application.port.in.ticketing.OpenTicketUseCase;
import it.unicam.cs.ids.hackhub.domain.valueobject.ids.HackathonId;
import it.unicam.cs.ids.hackhub.domain.valueobject.ids.TeamId;
import it.unicam.cs.ids.hackhub.domain.valueobject.ids.UserId;
import it.unicam.cs.ids.hackhub.presentation.dto.request.AddTicketMessageRequest;
import it.unicam.cs.ids.hackhub.presentation.dto.request.OpenTicketRequest;
import it.unicam.cs.ids.hackhub.presentation.dto.response.OpenTicketResponse;
import it.unicam.cs.ids.hackhub.presentation.dto.response.TicketMessageResponse;
import it.unicam.cs.ids.hackhub.presentation.dto.response.TicketResponse;
import it.unicam.cs.ids.hackhub.presentation.dto.utils.TicketStateFilter;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/hackathons/{hackathonId}")
public class TicketController {

    private final OpenTicketUseCase openTicketUseCase;

    public TicketController(
            OpenTicketUseCase openTicketUseCase
    ) {
        this.openTicketUseCase = openTicketUseCase;
    }

    @PostMapping("/teams/{teamId}/tickets")
    @ResponseStatus(HttpStatus.CREATED)
    public OpenTicketResponse openTicket(
            @PathVariable UUID hackathonId,
            @PathVariable UUID teamId,
            @RequestParam UUID requesterId, //da sostituire con l'id dell'utente autenticato @AuthenticationPrincipal AuthenticatedUser user
            @Valid @RequestBody OpenTicketRequest request
    ){
        var command = new OpenTicketCommand(
                new UserId(requesterId),
                new TeamId(teamId),
                new HackathonId(hackathonId),
                request.subject(),
                request.message()
        );

        var result = openTicketUseCase.openTicket(command);

        return new OpenTicketResponse(
                result.ticketId().id()
        );
    }

    @GetMapping("/tickets")
    public List<TicketResponse> listHackathonTickets(
            @PathVariable UUID hackathonId,
            @RequestParam(required = false) TicketStateFilter state,
            @RequestParam UUID mentorId //da sostituire con l'id dell'utente autenticato @AuthenticationPrincipal AuthenticatedUser user
    ){
        return null;
    }

    @GetMapping("/teams/{teamId}/tickets")
    public List<TicketResponse> listTeamTickets(
            @PathVariable UUID hackathonId,
            @PathVariable UUID teamId,
            @RequestParam(required = false) TicketStateFilter state,
            @RequestParam UUID teamMemberId //da sostituire con l'id dell'utente autenticato @AuthenticationPrincipal AuthenticatedUser user
    ){
        return null;
    }

    @GetMapping("/tickets/{ticketId}/messages")
    public List<TicketMessageResponse> listTicketMessages(
            @PathVariable UUID hackathonId,
            @PathVariable UUID ticketId,
            @RequestParam UUID requesterId //da sostituire con l'id dell'utente autenticato @AuthenticationPrincipal AuthenticatedUser user
    ){
        return null;
    }

    @PatchMapping("/tickets/{ticketId}/take-charge")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void takeInCharge(
            @PathVariable UUID hackathonId,
            @PathVariable UUID ticketId,
            @RequestParam UUID mentorId //da sostituire con l'id dell'utente autenticato @AuthenticationPrincipal AuthenticatedUser user
    ){}

    @PostMapping("/tickets/{ticketId}/messages")
    @ResponseStatus(HttpStatus.CREATED)
    public TicketMessageResponse addMessage(
            @PathVariable UUID hackathonId,
            @PathVariable UUID ticketId,
            @RequestParam UUID senderId, //da sostituire con l'id del mittente autenticato @AuthenticationPrincipal AuthenticatedUser user
            @Valid @RequestBody AddTicketMessageRequest request
    ){
        return null;
    }

    @PatchMapping("/tickets/{ticketId}/conclude")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void conclude(
            @PathVariable UUID hackathonId,
            @PathVariable UUID ticketId,
            @RequestParam UUID mentorId //da sostituire con l'id dell'utente autenticato @AuthenticationPrincipal AuthenticatedUser user
    ){}
}
