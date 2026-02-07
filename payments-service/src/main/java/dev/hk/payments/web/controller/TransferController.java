package dev.hk.payments.web.controller;

import dev.hk.payments.application.TransferApplicationService;
import dev.hk.payments.domain.model.Transfer;
import dev.hk.payments.web.dto.CreateTransferRequest;
import dev.hk.payments.web.dto.TransferResponse;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/v1/transfers")
@RequiredArgsConstructor
@Tag(name = "Transfers", description = "Create and query transfers")
public class TransferController {

    private final TransferApplicationService transferApplicationService;

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    @Operation(summary = "Create a transfer")
    public TransferResponse create(@Valid @RequestBody CreateTransferRequest req) {
        Transfer t = transferApplicationService.create(req);
        return toResponse(t);
    }

    @GetMapping("/{clientReference}")
    @Operation(summary = "Create a transfer")
    public TransferResponse getByClientReference(@PathVariable String clientReference) {
        Transfer t = transferApplicationService.getByClientReference(clientReference);
        return toResponse(t);
    }

    private static TransferResponse toResponse(Transfer t) {
        return TransferResponse.builder()
                .id(t.getId())
                .clientReference(t.getClientReference())
                .fromAccount(t.getFromAccount())
                .toAccount(t.getToAccount())
                .amount(t.getAmount())
                .currency(t.getCurrency())
                .status(t.getStatus())
                .createdAt(t.getCreatedAt())
                .updatedAt(t.getUpdatedAt())
                .build();
    }
}
