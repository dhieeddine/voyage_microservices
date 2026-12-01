package com.example.hotels.repository;

import com.example.hotels.domain.Chambre;
import jakarta.persistence.LockModeType;
import java.util.List;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface ChambreRepository extends JpaRepository<Chambre, Long> {

    List<Chambre> findByHotel_IdAndDisponibleTrue(Long hotelId);

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("select chambre from Chambre chambre where chambre.id = :id")
    Optional<Chambre> findByIdForUpdate(@Param("id") Long id);
}
