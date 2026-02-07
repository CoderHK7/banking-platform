package dev.hk.payments.infrastructure.kafka.event;

import lombok.Data;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.UUID;

@Data
public class LedgerPostedEvent {
    private UUID transferId;
    private UUID journalId;
    private String reference;
    private String fromAccount;
    private String toAccount;
    private BigDecimal amount;
    private String currency;
    private Instant postedAt;
}
