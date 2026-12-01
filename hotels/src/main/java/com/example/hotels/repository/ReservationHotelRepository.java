package com.example.hotels.repository;

import com.example.hotels.domain.ReservationHotel;
import com.example.hotels.domain.StatutReservationHotel;
import jakarta.persistence.LockModeType;
import java.time.LocalDate;
import java.util.List;
import java.util.Optional;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface ReservationHotelRepository extends JpaRepository<ReservationHotel, Long> {

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("select reservation from ReservationHotel reservation where reservation.id = :id")
    Optional<ReservationHotel> findByIdForUpdate(@Param("id") Long id);

    @Query("""
            select case when count(reservation) > 0 then true else false end
            from ReservationHotel reservation
            where reservation.chambre.id = :chambreId
              and reservation.statut = :statut
              and reservation.dateArrivee < :dateDepart
              and reservation.dateDepart > :dateArrivee
            """)
    boolean existsOverlappingReservation(
            @Param("chambreId") Long chambreId,
            @Param("dateArrivee") LocalDate dateArrivee,
            @Param("dateDepart") LocalDate dateDepart,
            @Param("statut") StatutReservationHotel statut);

}
