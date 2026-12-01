package com.enit.vols.repository;

import com.enit.vols.domain.ReservationVol;
import jakarta.persistence.LockModeType;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface ReservationVolRepository extends JpaRepository<ReservationVol, Long> {

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("select reservation from ReservationVol reservation where reservation.id = :id")
    Optional<ReservationVol> findByIdForUpdate(@Param("id") Long id);
}
