package com.example.orchestrateur.repository;

import com.example.orchestrateur.domain.Voyage;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;

public interface VoyageRepository extends JpaRepository<Voyage, Long> {

    Page<Voyage> findByDestinationContainingIgnoreCase(String destination, Pageable pageable);
}
