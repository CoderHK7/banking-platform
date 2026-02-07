package dev.hk.payments.web.error;

import dev.hk.payments.domain.exception.DuplicateTransferException;
import dev.hk.payments.domain.exception.InvalidTransferException;
import dev.hk.payments.domain.exception.TransferNotFoundException;
import org.springframework.http.HttpStatus;
import org.springframework.http.ProblemDetail;
import org.springframework.validation.FieldError;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

import java.util.LinkedHashMap;
import java.util.Map;

@RestControllerAdvice
public class ApiExceptionHandler {

    @ExceptionHandler(InvalidTransferException.class)
    public ProblemDetail handleInvalid(InvalidTransferException ex) {
        return problem(HttpStatus.BAD_REQUEST, "Invalid transfer", ex.getMessage());
    }

    @ExceptionHandler(DuplicateTransferException.class)
    public ProblemDetail handleDuplicate(DuplicateTransferException ex) {
        return problem(HttpStatus.CONFLICT, "Duplicate transfer", ex.getMessage());
    }

    @ExceptionHandler(TransferNotFoundException.class)
    public ProblemDetail handleNotFound(TransferNotFoundException ex) {
        return problem(HttpStatus.NOT_FOUND, "Transfer not found", ex.getMessage());
    }

    // ✅ Handles @Valid DTO validation failures
    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ProblemDetail handleValidation(MethodArgumentNotValidException ex) {
        ProblemDetail pd = problem(HttpStatus.BAD_REQUEST, "Validation failed", "One or more fields are invalid.");

        Map<String, String> errors = new LinkedHashMap<>();
        for (FieldError fe : ex.getBindingResult().getFieldErrors()) {
            errors.put(fe.getField(), fe.getDefaultMessage());
        }
        pd.setProperty("errors", errors);

        return pd;
    }

    // ✅ Keep this LAST. Do NOT throw away information, but avoid masking known errors.
    @ExceptionHandler(Exception.class)
    public ProblemDetail handleUnexpected(Exception ex) {
        // In production you’d log ex with traceId; here we just return a safe message.
        return problem(HttpStatus.INTERNAL_SERVER_ERROR, "Internal server error",
                "Unexpected error occurred. Check server logs for details.");
    }

    private ProblemDetail problem(HttpStatus status, String title, String detail) {
        ProblemDetail pd = ProblemDetail.forStatus(status);
        pd.setTitle(title);
        pd.setDetail(detail);
        return pd;
    }
}
