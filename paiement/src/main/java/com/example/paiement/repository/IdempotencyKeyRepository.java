package com.example.paiement.repository;

import com.example.paiement.domain.IdempotencyKey;
import jakarta.persistence.LockModeType;
import java.util.Optional;
import java.util.UUID;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface IdempotencyKeyRepository extends JpaRepository<IdempotencyKey, Long> {

    Optional<IdempotencyKey> findByKey(UUID key);

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("select idempotencyKey from IdempotencyKey idempotencyKey where idempotencyKey.key = :key")
    Optional<IdempotencyKey> findByKeyForUpdate(@Param("key") UUID key);
}
