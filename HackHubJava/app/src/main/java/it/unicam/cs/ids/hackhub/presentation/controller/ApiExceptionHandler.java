package it.unicam.cs.ids.hackhub.presentation.controller;

import it.unicam.cs.ids.hackhub.application.exception.*;
import org.springframework.http.HttpStatus;
import org.springframework.http.ProblemDetail;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestControllerAdvice;

/** Converts invalid domain or request arguments into HTTP 400 problem responses. */
@RestControllerAdvice
public class ApiExceptionHandler {
    @ExceptionHandler(IllegalArgumentException.class)
    @ResponseStatus(HttpStatus.BAD_REQUEST)
    public ProblemDetail handleInvalidRequest(IllegalArgumentException exception) {
        return ProblemDetail.forStatusAndDetail(HttpStatus.BAD_REQUEST, exception.getMessage());
    }

    @ExceptionHandler(UserAlreadyInTeamException.class)
    @ResponseStatus(HttpStatus.CONFLICT)
    public ProblemDetail handleUserAlreadyInTeam(UserAlreadyInTeamException exception) {
        return ProblemDetail.forStatusAndDetail(HttpStatus.CONFLICT, exception.getMessage());
    }

    @ExceptionHandler(TeamMemberNotAuthorizedException.class)
    @ResponseStatus(HttpStatus.FORBIDDEN)
    public ProblemDetail handleUnauthorizedTeamMember(TeamMemberNotAuthorizedException exception) {
        return ProblemDetail.forStatusAndDetail(HttpStatus.FORBIDDEN, exception.getMessage());
    }

    @ExceptionHandler(JudgeNotAuthorizedException.class)
    @ResponseStatus(HttpStatus.FORBIDDEN)
    public ProblemDetail handleUnauthorizedJudge(JudgeNotAuthorizedException exception) {
        return ProblemDetail.forStatusAndDetail(HttpStatus.FORBIDDEN, exception.getMessage());
    }

    @ExceptionHandler(OrganizerNotAuthorizedException.class)
    @ResponseStatus(HttpStatus.FORBIDDEN)
    public ProblemDetail handleUnauthorizedOrganizer(OrganizerNotAuthorizedException exception) {
        return ProblemDetail.forStatusAndDetail(HttpStatus.FORBIDDEN, exception.getMessage());
    }

    @ExceptionHandler(EvaluationsIncompleteException.class)
    @ResponseStatus(HttpStatus.CONFLICT)
    public ProblemDetail handleIncompleteEvaluations(EvaluationsIncompleteException exception) {
        return ProblemDetail.forStatusAndDetail(HttpStatus.CONFLICT, exception.getMessage());
    }

    @ExceptionHandler({
            RankingNotAvailableException.class,
            HackathonAlreadyConcludedException.class
    })
    @ResponseStatus(HttpStatus.CONFLICT)
    public ProblemDetail handleRankingConflict(RuntimeException exception) {
        return ProblemDetail.forStatusAndDetail(HttpStatus.CONFLICT, exception.getMessage());
    }

    @ExceptionHandler({
            HackathonNotConcludedException.class,
            PrizeAlreadyPaidException.class,
            WinnerNotAvailableException.class
    })
    @ResponseStatus(HttpStatus.CONFLICT)
    public ProblemDetail handlePrizeConflict(RuntimeException exception) {
        return ProblemDetail.forStatusAndDetail(HttpStatus.CONFLICT, exception.getMessage());
    }

    @ExceptionHandler(PaymentMethodException.class)
    @ResponseStatus(HttpStatus.BAD_REQUEST)
    public ProblemDetail handlePaymentMethod(PaymentMethodException exception) {
        return ProblemDetail.forStatusAndDetail(HttpStatus.BAD_REQUEST, exception.getMessage());
    }

    @ExceptionHandler(PaymentProviderException.class)
    @ResponseStatus(HttpStatus.BAD_GATEWAY)
    public ProblemDetail handlePaymentProvider(PaymentProviderException exception) {
        return ProblemDetail.forStatusAndDetail(HttpStatus.BAD_GATEWAY, exception.getMessage());
    }

    @ExceptionHandler(EvaluationAlreadyCompletedException.class)
    @ResponseStatus(HttpStatus.CONFLICT)
    public ProblemDetail handleEvaluationAlreadyCompleted(EvaluationAlreadyCompletedException exception) {
        return ProblemDetail.forStatusAndDetail(HttpStatus.CONFLICT, exception.getMessage());
    }

    @ExceptionHandler({HackathonNotFoundException.class, TeamNotFoundException.class})
    @ResponseStatus(HttpStatus.NOT_FOUND)
    public ProblemDetail handleRegistrationTargetNotFound(TeamRegistrationException exception) {
        return ProblemDetail.forStatusAndDetail(HttpStatus.NOT_FOUND, exception.getMessage());
    }

    @ExceptionHandler(SubmissionNotFoundException.class)
    @ResponseStatus(HttpStatus.NOT_FOUND)
    public ProblemDetail handleSubmissionNotFound(SubmissionNotFoundException exception) {
        return ProblemDetail.forStatusAndDetail(HttpStatus.NOT_FOUND, exception.getMessage());
    }

    @ExceptionHandler({TicketNotFoundException.class, TicketAccessDeniedException.class})
    @ResponseStatus(HttpStatus.NOT_FOUND)
    public ProblemDetail handleTicketNotFoundOrInaccessible(RuntimeException exception) {
        return ProblemDetail.forStatusAndDetail(HttpStatus.NOT_FOUND, "The ticket was not found.");
    }

    @ExceptionHandler(TeamRegistrationException.class)
    @ResponseStatus(HttpStatus.CONFLICT)
    public ProblemDetail handleTeamRegistration(TeamRegistrationException exception) {
        return ProblemDetail.forStatusAndDetail(HttpStatus.CONFLICT, exception.getMessage());
    }

    @ExceptionHandler(TeamNotRegisteredException.class)
    @ResponseStatus(HttpStatus.CONFLICT)
    public ProblemDetail handleTeamNotRegistered(TeamNotRegisteredException exception) {
        return ProblemDetail.forStatusAndDetail(HttpStatus.CONFLICT, exception.getMessage());
    }

    @ExceptionHandler(MentorNotAuthorizedException.class)
    @ResponseStatus(HttpStatus.FORBIDDEN)
    public ProblemDetail handleMentorNotAuthorized(MentorNotAuthorizedException exception) {
        return ProblemDetail.forStatusAndDetail(HttpStatus.FORBIDDEN, exception.getMessage());
    }

    @ExceptionHandler(TicketNotOpenException.class)
    @ResponseStatus(HttpStatus.CONFLICT)
    public ProblemDetail handleTicketAlreadyAssigned(TicketNotOpenException exception) {
        return ProblemDetail.forStatusAndDetail(HttpStatus.CONFLICT, exception.getMessage());
    }

    @ExceptionHandler(TicketNotAssociatedWithHackathonException.class)
    @ResponseStatus(HttpStatus.CONFLICT)
    public ProblemDetail handleTicketNotAssociatedWithHackathon(TicketNotAssociatedWithHackathonException exception) {
        return ProblemDetail.forStatusAndDetail(HttpStatus.CONFLICT, exception.getMessage());
    }
}
