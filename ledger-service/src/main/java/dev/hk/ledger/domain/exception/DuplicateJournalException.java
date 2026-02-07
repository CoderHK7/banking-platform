package dev.hk.ledger.domain.exception;

public class DuplicateJournalException extends RuntimeException {
    public DuplicateJournalException(String message) {
        super(message);
    }
}
