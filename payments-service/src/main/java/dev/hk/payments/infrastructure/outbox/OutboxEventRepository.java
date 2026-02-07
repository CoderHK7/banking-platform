package dev.hk.payments.infrastructure.outbox;

import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.UUID;

public interface OutboxEventRepository extends JpaRepository<OutboxMessage, UUID> {
    List<OutboxMessage> findTop50ByStatusOrderByCreatedAtAsc(String status);
}
