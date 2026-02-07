package dev.hk.ledger.infrastructure.kafka.event;

import lombok.Builder;
import lombok.Value;

import java.time.Instant;
import java.util.UUID;

@Value
@Builder
public class LedgerRejectedEvent {
    UUID transferId;
    String reference;   // transferId as string
    String reason;
    Instant rejectedAt;
}
