package dev.hk.payments.infrastructure.kafka.event;

import lombok.Data;

import java.time.Instant;
import java.util.UUID;

@Data
public class LedgerRejectedEvent {
    private UUID transferId;
    private String reference;
    private String reason;
    private Instant rejectedAt;
}
