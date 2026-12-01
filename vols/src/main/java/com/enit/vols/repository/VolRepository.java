package com.enit.vols.repository;

import com.enit.vols.domain.Vol;
import jakarta.persistence.LockModeType;
import java.util.List;
import java.util.Optional;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface VolRepository extends JpaRepository<Vol, Long> {

    List<Vol> findByDepart(String depart);

    List<Vol> findByDestination(String destination);

    List<Vol> findByDepartAndDestination(String depart, String destination);

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("select vol from Vol vol where vol.id = :id")
    Optional<Vol> findByIdForUpdate(@Param("id") Long id);
}
