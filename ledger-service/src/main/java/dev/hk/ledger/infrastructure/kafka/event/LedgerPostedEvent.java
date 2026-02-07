package dev.hk.ledger.infrastructure.kafka.event;

import lombok.Builder;
import lombok.Value;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.UUID;

@Value
@Builder
public class LedgerPostedEvent {
    UUID transferId;
    UUID journalId;
    String reference;    // transferId as string
    String fromAccount;
    String toAccount;
    BigDecimal amount;
    String currency;
    Instant postedAt;
}
