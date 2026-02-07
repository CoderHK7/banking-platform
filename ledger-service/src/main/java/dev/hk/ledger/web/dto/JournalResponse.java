package dev.hk.ledger.web.dto;

import dev.hk.ledger.domain.model.JournalStatus;
import lombok.Builder;
import lombok.Value;

import java.time.Instant;
import java.util.List;
import java.util.UUID;

@Value
@Builder
public class JournalResponse {
    UUID id;
    String reference;
    JournalStatus status;
    Instant createdAt;
    List<Entry> entries;

    @Value
    @Builder
    public static class Entry {
        UUID id;
        String accountId;
        String type;
        java.math.BigDecimal amount;
        String currency;
    }
}
