package dev.hk.ledger.domain.model;

import jakarta.persistence.*;
import lombok.*;

import java.time.Instant;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
@Entity
@Table(name = "journals",
        indexes = {
                @Index(name = "idx_journals_reference", columnList = "reference", unique = true)
        })
public class Journal {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    /**
     * This is a unique reference from outside (later: transferId or eventId).
     * For REST v1, we'll accept it from client and keep it unique.
     */
    @Column(nullable = false, unique = true, length = 64)
    private String reference;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 16)
    private JournalStatus status;

    @Column(nullable = false)
    private Instant createdAt;

    @OneToMany(mappedBy = "journal", cascade = CascadeType.ALL, orphanRemoval = true)
    @Builder.Default
    private List<JournalEntry> entries = new ArrayList<>();

    @PrePersist
    void onCreate() {
        if (createdAt == null) createdAt = Instant.now();
        if (status == null) status = JournalStatus.POSTED;
    }

    public void addEntry(JournalEntry entry) {
        entry.setJournal(this);
        this.entries.add(entry);
    }
}
