package dev.hk.ledger.domain.exception;

public class LedgerProcessingException extends RuntimeException {
    public LedgerProcessingException(String message) {
        super(message);
    }
}
