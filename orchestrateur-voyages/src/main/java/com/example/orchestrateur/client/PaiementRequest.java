package com.example.orchestrateur.client;

import java.math.BigDecimal;

public record PaiementRequest(
        String reservationId, BigDecimal montant, String devise, String methodePaiement) {
}
