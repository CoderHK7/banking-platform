package dev.hk.payments.infrastructure.kafka.event;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import lombok.*;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.UUID;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@JsonIgnoreProperties(ignoreUnknown = true)
public class TransferInitiatedEvent {
    private UUID transferId;
    private String clientReference;
    private String fromAccount;
    private String toAccount;
    private BigDecimal amount;
    private String currency;
    private Instant createdAt;
}
