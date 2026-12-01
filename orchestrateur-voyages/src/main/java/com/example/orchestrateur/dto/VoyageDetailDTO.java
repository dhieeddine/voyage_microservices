package com.example.orchestrateur.dto;

import java.util.List;

public record VoyageDetailDTO(
        VoyageDTO voyage,
        VolDTO vol,
        HotelDTO hotel,
        List<ReservationResponse> reservations,
        PaiementDTO dernierPaiement) {
}
