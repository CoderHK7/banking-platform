package dev.hk.payments.infrastructure.persistence;

import dev.hk.payments.domain.model.Transfer;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;
import java.util.UUID;

public interface TransferRepository extends JpaRepository<Transfer, UUID> {
    Optional<Transfer> findByClientReference(String clientReference);
    boolean existsByClientReference(String clientReference);

}
