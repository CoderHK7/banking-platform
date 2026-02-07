package dev.hk.payments.application;

import dev.hk.payments.domain.exception.DuplicateTransferException;
import dev.hk.payments.domain.exception.InvalidTransferException;
import dev.hk.payments.domain.exception.TransferNotFoundException;
import dev.hk.payments.domain.model.Transfer;
import dev.hk.payments.domain.model.TransferStatus;
import dev.hk.payments.infrastructure.kafka.event.TransferInitiatedEvent;
import dev.hk.payments.infrastructure.outbox.OutboxWriter;
import dev.hk.payments.infrastructure.persistence.TransferRepository;
import dev.hk.payments.web.dto.CreateTransferRequest;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.UUID;

@Service
@RequiredArgsConstructor
public class TransferApplicationService {

    private final TransferRepository transferRepository;
    private final OutboxWriter outboxWriter; // ✅ must be final so Spring injects it

    @Transactional
    public Transfer create(CreateTransferRequest req) {

        if (req.getFromAccount().equals(req.getToAccount())) {
            throw new InvalidTransferException("fromAccount and toAccount must be different");
        }

        if (transferRepository.existsByClientReference(req.getClientReference())) {
            throw new DuplicateTransferException(
                    "Transfer already exists for clientReference: " + req.getClientReference()
            );
        }

        Transfer transfer = Transfer.builder()
                .clientReference(req.getClientReference())
                .fromAccount(req.getFromAccount())
                .toAccount(req.getToAccount())
                .amount(req.getAmount())
                .currency(req.getCurrency())
                .status(TransferStatus.PENDING)
                .build();

        Transfer savedTransfer = transferRepository.save(transfer);

        outboxWriter.write(
                "Transfer",
                savedTransfer.getId().toString(),
                "TransferInitiated",
                TransferInitiatedEvent.builder()
                        .transferId(savedTransfer.getId())
                        .clientReference(savedTransfer.getClientReference())
                        .fromAccount(savedTransfer.getFromAccount())
                        .toAccount(savedTransfer.getToAccount())
                        .amount(savedTransfer.getAmount())
                        .currency(savedTransfer.getCurrency())
                        .createdAt(savedTransfer.getCreatedAt())
                        .build()
        );

        return savedTransfer;
    }

    @Transactional(readOnly = true)
    public Transfer getByClientReference(String clientReference) {
        return transferRepository.findByClientReference(clientReference)
                .orElseThrow(() -> new TransferNotFoundException(
                        "No transfer found for clientReference: " + clientReference
                ));
    }

    @Transactional
    public void markSuccess(UUID transferId) {
        Transfer transfer = transferRepository.findById(transferId)
                .orElseThrow(() -> new TransferNotFoundException("No transfer found for id: " + transferId));

        if (transfer.getStatus() == TransferStatus.SUCCESS) return;

        transfer.setStatus(TransferStatus.SUCCESS);
        transferRepository.save(transfer);
    }

    @Transactional
    public void markFailed(UUID transferId) {
        Transfer transfer = transferRepository.findById(transferId)
                .orElseThrow(() -> new TransferNotFoundException("No transfer found for id: " + transferId));

        if (transfer.getStatus() == TransferStatus.FAILED) return;

        transfer.setStatus(TransferStatus.FAILED);
        transferRepository.save(transfer);
    }
}
