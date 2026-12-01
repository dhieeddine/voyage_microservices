package com.example.orchestrateur.dto;

import java.math.BigDecimal;
import java.time.LocalDateTime;

public record PaiementDTO(
        Long id,
        String reservationId,
        BigDecimal montant,
        String devise,
        String statut,
        String methodePaiement,
        LocalDateTime dateCreation,
        LocalDateTime dateTraitement) {
}
