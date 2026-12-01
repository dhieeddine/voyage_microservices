package com.example.paiement.dto;

import com.example.paiement.domain.StatutPaiement;
import java.math.BigDecimal;
import java.time.LocalDateTime;

public record PaiementResponse(
        Long id,
        String reservationId,
        BigDecimal montant,
        String devise,
        StatutPaiement statut,
        String methodePaiement,
        LocalDateTime dateCreation,
        LocalDateTime dateTraitement) {
}
