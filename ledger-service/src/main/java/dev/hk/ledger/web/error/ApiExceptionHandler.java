package dev.hk.ledger.web.error;

import dev.hk.ledger.domain.exception.*;
import org.springframework.http.HttpStatus;
import org.springframework.http.ProblemDetail;
import org.springframework.web.bind.annotation.*;

@RestControllerAdvice
public class ApiExceptionHandler {

    @ExceptionHandler(InvalidJournalException.class)
    @ResponseStatus(HttpStatus.BAD_REQUEST)
    public ProblemDetail invalid(InvalidJournalException ex) {
        return problem(HttpStatus.BAD_REQUEST, "Invalid journal", ex.getMessage());
    }

    @ExceptionHandler(DuplicateJournalException.class)
    @ResponseStatus(HttpStatus.CONFLICT)
    public ProblemDetail duplicate(DuplicateJournalException ex) {
        return problem(HttpStatus.CONFLICT, "Duplicate journal", ex.getMessage());
    }

    @ExceptionHandler(JournalNotFoundException.class)
    @ResponseStatus(HttpStatus.NOT_FOUND)
    public ProblemDetail notFound(JournalNotFoundException ex) {
        return problem(HttpStatus.NOT_FOUND, "Not found", ex.getMessage());
    }

    private ProblemDetail problem(HttpStatus status, String title, String detail) {
        ProblemDetail pd = ProblemDetail.forStatus(status);
        pd.setTitle(title);
        pd.setDetail(detail);
        return pd;
    }
}
