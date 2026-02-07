package dev.hk.payments.web.dto;

import dev.hk.payments.domain.model.TransferStatus;
import lombok.Builder;
import lombok.Value;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.UUID;

@Value
@Builder
public class TransferResponse {
    UUID id;
    String clientReference;
    String fromAccount;
    String toAccount;
    BigDecimal amount;
    String currency;
    TransferStatus status;
    Instant createdAt;
    Instant updatedAt;
}
