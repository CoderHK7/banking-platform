package dev.hk.ledger.infrastructure.persistence;

import dev.hk.ledger.domain.model.Journal;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;
import java.util.UUID;

public interface JournalRepository extends JpaRepository<Journal, UUID> {

    boolean existsByReference(String reference);

    @EntityGraph(attributePaths = "entries")
    Optional<Journal> findByReference(String reference);

    @Override
    @EntityGraph(attributePaths = "entries")
    Optional<Journal> findById(UUID id);
}
