package com.example.paiement.repository;

import com.example.paiement.domain.Paiement;
import jakarta.persistence.LockModeType;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface PaiementRepository extends JpaRepository<Paiement, Long> {

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("select paiement from Paiement paiement where paiement.id = :id")
    Optional<Paiement> findByIdForUpdate(@Param("id") Long id);
}
