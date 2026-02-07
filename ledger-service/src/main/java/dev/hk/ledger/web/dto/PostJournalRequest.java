package dev.hk.ledger.web.dto;

import jakarta.validation.Valid;
import jakarta.validation.constraints.*;
import lombok.Data;

import java.util.List;

@Data
public class PostJournalRequest {

    @NotBlank
    @Size(max = 64)
    private String reference;

    @NotEmpty
    private List<@Valid Entry> entries;

    @Data
    public static class Entry {

        @NotBlank
        @Size(max = 64)
        private String accountId;

        @NotBlank
        @Pattern(regexp = "DEBIT|CREDIT", message = "type must be DEBIT or CREDIT")
        private String type;

        @NotNull
        @DecimalMin(value = "0.01")
        private java.math.BigDecimal amount;

        @NotBlank
        @Size(min = 3, max = 3)
        private String currency;
    }
}
