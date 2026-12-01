package com.example.orchestrateur.dto;

import java.math.BigDecimal;
import java.time.LocalDate;

public record VoyageDTO(
        Long id,
        String titre,
        String destination,
        Long volId,
        Long hotelId,
        Long chambreId,
        LocalDate dateArrivee,
        LocalDate dateDepart,
        BigDecimal prixParPersonne,
        String devise) {
}
