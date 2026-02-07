package dev.hk.payments.web.dto;

import jakarta.validation.constraints.*;
import lombok.Data;

import java.math.BigDecimal;

@Data
public class CreateTransferRequest {

    /**
     * Client-provided unique reference.
     * This is NOT idempotency yet (Redis will handle that later).
     */
    @NotBlank
    @Size(max = 64)
    private String clientReference;

    @NotBlank
    @Size(max = 64)
    private String fromAccount;

    @NotBlank
    @Size(max = 64)
    private String toAccount;

    @NotNull
    @DecimalMin(value = "0.01")
    private BigDecimal amount;

    @NotBlank
    @Size(min = 3, max = 3)
    private String currency;
}
