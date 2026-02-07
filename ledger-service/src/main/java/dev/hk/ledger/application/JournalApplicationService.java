package dev.hk.ledger.application;

import dev.hk.ledger.domain.exception.DuplicateJournalException;
import dev.hk.ledger.domain.exception.InvalidJournalException;
import dev.hk.ledger.domain.exception.JournalNotFoundException;
import dev.hk.ledger.domain.model.EntryType;
import dev.hk.ledger.domain.model.Journal;
import dev.hk.ledger.domain.model.JournalEntry;
import dev.hk.ledger.domain.model.JournalStatus;
import dev.hk.ledger.infrastructure.kafka.LedgerEventProducer;
import dev.hk.ledger.infrastructure.kafka.event.LedgerPostedEvent;
import dev.hk.ledger.infrastructure.kafka.event.TransferInitiatedEvent;
import dev.hk.ledger.infrastructure.persistence.JournalRepository;
import dev.hk.ledger.web.dto.PostJournalRequest;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.HashSet;
import java.util.Set;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class JournalApplicationService {

    private final JournalRepository journalRepository;
    private final LedgerEventProducer ledgerEventProducer;

    @Transactional
    public Journal post(PostJournalRequest req) {
        if (journalRepository.existsByReference(req.getReference())) {
            throw new DuplicateJournalException("Journal already exists for reference: " + req.getReference());
        }

        if (req.getEntries().size() < 2) {
            throw new InvalidJournalException("At least 2 entries are required (one debit, one credit).");
        }

        BigDecimal debitTotal = BigDecimal.ZERO;
        BigDecimal creditTotal = BigDecimal.ZERO;

        Set<String> currencies = new HashSet<>();
        for (PostJournalRequest.Entry e : req.getEntries()) {
            currencies.add(e.getCurrency());

            if (e.getAmount() == null || e.getAmount().compareTo(BigDecimal.ZERO) <= 0) {
                throw new InvalidJournalException("Entry amount must be > 0");
            }

            if ("DEBIT".equals(e.getType())) debitTotal = debitTotal.add(e.getAmount());
            else if ("CREDIT".equals(e.getType())) creditTotal = creditTotal.add(e.getAmount());
            else throw new InvalidJournalException("Entry type must be DEBIT or CREDIT");
        }

        if (currencies.size() != 1) {
            throw new InvalidJournalException("All entries must have the same currency.");
        }

        if (debitTotal.compareTo(creditTotal) != 0) {
            throw new InvalidJournalException("Double-entry rule violated: total debit must equal total credit.");
        }

        Journal journal = Journal.builder()
                .reference(req.getReference())
                .status(JournalStatus.POSTED)
                .build();

        for (PostJournalRequest.Entry e : req.getEntries()) {
            JournalEntry entry = JournalEntry.builder()
                    .accountId(e.getAccountId())
                    .type(EntryType.valueOf(e.getType()))
                    .amount(e.getAmount())
                    .currency(e.getCurrency())
                    .build();
            journal.addEntry(entry);
        }

        return journalRepository.save(journal);
    }

    @Transactional(readOnly = true)
    public Journal get(UUID id) {
        return journalRepository.findById(id)
                .orElseThrow(() -> new JournalNotFoundException("Journal not found: " + id));
    }

    @Transactional(readOnly = true)
    public Journal getByReference(String reference) {
        return journalRepository.findByReference(reference)
                .orElseThrow(() -> new JournalNotFoundException("Journal not found for reference: " + reference));
    }

    @Transactional
    public Journal postFromTransferEvent(TransferInitiatedEvent event) {

        String reference = event.getTransferId().toString();

        if (journalRepository.existsByReference(reference)) {
            throw new DuplicateJournalException("Journal already exists for reference: " + reference);
        }

        Journal journal = Journal.builder()
                .reference(reference)
                .status(JournalStatus.POSTED)
                .build();

        journal.addEntry(JournalEntry.builder()
                .accountId(event.getFromAccount())
                .type(EntryType.DEBIT)
                .amount(event.getAmount())
                .currency(event.getCurrency())
                .build());

        journal.addEntry(JournalEntry.builder()
                .accountId(event.getToAccount())
                .type(EntryType.CREDIT)
                .amount(event.getAmount())
                .currency(event.getCurrency())
                .build());

        Journal saved = journalRepository.save(journal);

        // ✅ Publish result event (Ledger → Payments)
        ledgerEventProducer.publishLedgerPosted(
                LedgerPostedEvent.builder()
                        .transferId(event.getTransferId())
                        .journalId(saved.getId())
                        .reference(reference)
                        .fromAccount(event.getFromAccount())
                        .toAccount(event.getToAccount())
                        .amount(event.getAmount())
                        .currency(event.getCurrency())
                        .postedAt(Instant.now())
                        .build()
        );

        return saved;
    }
}
