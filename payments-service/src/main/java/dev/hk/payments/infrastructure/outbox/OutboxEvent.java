package dev.hk.payments.infrastructure.outbox;

import jakarta.persistence.*;
import lombok.*;

import java.time.Instant;
import java.util.UUID;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
@Entity
@Table(name = "outbox_events", indexes = {
        @Index(name = "idx_outbox_status_created", columnList = "status,createdAt")
})
public class OutboxEvent {

    public enum Status {
        NEW, SENT, FAILED
    }

    @Id
    @GeneratedValue
    private UUID id;

    @Column(nullable = false)
    private String aggregateType;   // e.g., "Transfer"

    @Column(nullable = false)
    private String aggregateId;     // transferId as string

    @Column(nullable = false)
    private String eventType;       // e.g., "TransferInitiated"

    @Lob
    @Column(nullable = false)
    private String payload;         // JSON payload

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private Status status;

    @Column(nullable = false)
    private Instant createdAt;

    private Instant sentAt;

    @Column(length = 1000)
    private String lastError;
}
