package com.example.orchestrateur.dto;

import com.example.orchestrateur.domain.StatutReservation;
import java.math.BigDecimal;
import java.time.Instant;
import java.util.UUID;

public record ReservationResponse(
        UUID id,
        Long voyageId,
        String userId,
        Integer nbPlaces,
        StatutReservation statut,
        Long reservationVolId,
        Long reservationHotelId,
        Long paiementId,
        BigDecimal montant,
        String devise,
        Instant dateCreation) {
}
