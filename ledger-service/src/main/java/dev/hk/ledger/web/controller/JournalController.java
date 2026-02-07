package dev.hk.ledger.web.controller;

import dev.hk.ledger.application.JournalApplicationService;
import dev.hk.ledger.domain.model.Journal;
import dev.hk.ledger.domain.model.JournalEntry;
import dev.hk.ledger.web.dto.JournalResponse;
import dev.hk.ledger.web.dto.PostJournalRequest;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

import java.util.UUID;

@RestController
@RequestMapping("/api/v1/journals")
@RequiredArgsConstructor
public class JournalController {

    private final JournalApplicationService journalService;

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public JournalResponse post(@Valid @RequestBody PostJournalRequest req) {
        return toResponse(journalService.post(req));
    }

    @GetMapping("/{id}")
    public JournalResponse get(@PathVariable UUID id) {
        return toResponse(journalService.get(id));
    }

    @GetMapping("/by-reference/{reference}")
    public JournalResponse getByReference(@PathVariable String reference) {
        return toResponse(journalService.getByReference(reference));
    }

    private static JournalResponse toResponse(Journal j) {
        return JournalResponse.builder()
                .id(j.getId())
                .reference(j.getReference())
                .status(j.getStatus())
                .createdAt(j.getCreatedAt())
                .entries(j.getEntries().stream().map(JournalController::toEntry).toList())
                .build();
    }

    private static JournalResponse.Entry toEntry(JournalEntry e) {
        return JournalResponse.Entry.builder()
                .id(e.getId())
                .accountId(e.getAccountId())
                .type(e.getType().name())
                .amount(e.getAmount())
                .currency(e.getCurrency())
                .build();
    }
}
