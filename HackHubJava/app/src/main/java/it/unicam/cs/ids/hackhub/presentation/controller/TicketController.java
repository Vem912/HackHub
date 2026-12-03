package it.unicam.cs.ids.hackhub.presentation.controller;

import it.unicam.cs.ids.hackhub.application.dto.command.OpenTicketCommand;
import it.unicam.cs.ids.hackhub.application.dto.command.ticketing.*;
import it.unicam.cs.ids.hackhub.application.port.in.ticketing.*;
import it.unicam.cs.ids.hackhub.domain.valueobject.ids.HackathonId;
import it.unicam.cs.ids.hackhub.domain.valueobject.ids.TeamId;
import it.unicam.cs.ids.hackhub.domain.valueobject.ids.TicketId;
import it.unicam.cs.ids.hackhub.domain.valueobject.ids.UserId;
import it.unicam.cs.ids.hackhub.presentation.dto.request.AddTicketMessageRequest;
import it.unicam.cs.ids.hackhub.presentation.dto.request.OpenTicketRequest;
import it.unicam.cs.ids.hackhub.presentation.dto.response.OpenTicketResponse;
import it.unicam.cs.ids.hackhub.presentation.dto.response.TicketMessageResponse;
import it.unicam.cs.ids.hackhub.presentation.dto.response.TicketResponse;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/hackathons/{hackathonId}")
public class TicketController {

    private final OpenTicketUseCase openTicketUseCase;
    private final ListTicketsUseCase listTicketsUseCase;
    private final ListTicketMessagesUseCase listTicketMessagesUseCase;
    private final TakeInChargeTicketUseCase takeInChargeTicketUseCase;
    private final AddTicketMessageUseCase addTicketMessageUseCase;

    public TicketController(
            OpenTicketUseCase openTicketUseCase, ListTicketsUseCase listTicketsUseCase, ListTicketMessagesUseCase listTicketMessagesUseCase, TakeInChargeTicketUseCase takeInChargeTicketUseCase, AddTicketMessageUseCase addTicketMessageUseCase
    ) {
        this.openTicketUseCase = openTicketUseCase;
        this.listTicketsUseCase = listTicketsUseCase;
        this.listTicketMessagesUseCase = listTicketMessagesUseCase;
        this.takeInChargeTicketUseCase = takeInChargeTicketUseCase;
        this.addTicketMessageUseCase = addTicketMessageUseCase;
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
    @ResponseStatus(HttpStatus.CREATED)
    public List<TicketResponse> listHackathonTickets(
            @PathVariable UUID hackathonId,
            //@RequestParam(required = false) TicketStateFilter state, TODO funzione di filtraggio da implementare
            @RequestParam UUID mentorId //da sostituire con l'id dell'utente autenticato @AuthenticationPrincipal AuthenticatedUser user
    ){
        var command = new ListHackathonTicketsCommand(
                new HackathonId(hackathonId),
                new UserId(mentorId)
        );

        var result = listTicketsUseCase.listHackathonTickets(command);

        return result.stream()
                .map(ticket -> new TicketResponse(
                        ticket.ticketId().id(),
                        ticket.requesterId().value(),
                        ticket.subject(),
                        ticket.createdAt(),
                        ticket.state().name()
                ))
                .toList();
    }

    @GetMapping("/teams/{teamId}/tickets")
    @ResponseStatus(HttpStatus.CREATED)
    public List<TicketResponse> listTeamTickets(
            @PathVariable UUID hackathonId,
            @PathVariable UUID teamId,
            //@RequestParam(required = false) TicketStateFilter state, TODO funzione di filtraggio da implementare
            @RequestParam UUID teamMemberId //da sostituire con l'id dell'utente autenticato @AuthenticationPrincipal AuthenticatedUser user
    ){
        var command = new ListTeamTicketsCommand(
                new HackathonId(hackathonId),
                new TeamId(teamId),
                new UserId(teamMemberId)
        );

        var result = listTicketsUseCase.listTeamTickets(command);

        return result.stream()
                .map(ticket -> new TicketResponse(
                        ticket.ticketId().id(),
                        ticket.requesterId().value(),
                        ticket.subject(),
                        ticket.createdAt(),
                        ticket.state().name()
                ))
                .toList();
    }

    @GetMapping("/tickets/{ticketId}/messages")
    @ResponseStatus(HttpStatus.OK)
    public List<TicketMessageResponse> listTicketMessages(
            @PathVariable UUID ticketId,
            @RequestParam UUID requesterId //da sostituire con l'id dell'utente autenticato @AuthenticationPrincipal AuthenticatedUser user
    ){
        var command = new ListTicketMessagesCommand(
                new TicketId(ticketId),
                new UserId(requesterId)
        );

        var result = listTicketMessagesUseCase.listTicketMessages(command);

        return result.stream()
                .map(message -> new TicketMessageResponse(
                        message.messageId().id(),
                        message.senderId().value(),
                        message.authorType().name(),
                        message.content(),
                        message.timestamp()
                ))
                .toList();
    }

    @PatchMapping("/tickets/{ticketId}/take-charge")
    @ResponseStatus(HttpStatus.OK)
    public void takeInCharge(
            @PathVariable UUID hackathonId,
            @PathVariable UUID ticketId,
            @RequestParam UUID mentorId //da sostituire con l'id dell'utente autenticato @AuthenticationPrincipal AuthenticatedUser user
    ){
        var command = new TakeInChargeTicketCommand(
                new HackathonId(hackathonId),
                new TicketId(ticketId),
                new UserId(mentorId)
        );
        takeInChargeTicketUseCase.takeInChargeTicket(command);
    }

    @PostMapping("/tickets/{ticketId}/messages")
    @ResponseStatus(HttpStatus.CREATED)
    public TicketMessageResponse addMessage(
            @PathVariable UUID hackathonId,
            @PathVariable UUID ticketId,
            @RequestParam UUID senderId, //da sostituire con l'id del mittente autenticato @AuthenticationPrincipal AuthenticatedUser user
            @Valid @RequestBody AddTicketMessageRequest request
    ){
        var command = new AddTicketMessageCommand(
                new HackathonId(hackathonId),
                new TicketId(ticketId),
                new UserId(senderId),
                request.message()
        );

        var result = addTicketMessageUseCase.addTicketMessage(command);

        return new TicketMessageResponse(
                result.messageId().id(),
                result.senderId().value(),
                result.authorType().name(),
                result.content(),
                result.timestamp()
        );
    }

    @PatchMapping("/tickets/{ticketId}/conclude")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void conclude(
            @PathVariable UUID hackathonId,
            @PathVariable UUID ticketId,
            @RequestParam UUID mentorId //da sostituire con l'id dell'utente autenticato @AuthenticationPrincipal AuthenticatedUser user
    ){}
}
