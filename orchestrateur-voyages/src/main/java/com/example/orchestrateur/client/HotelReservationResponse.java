package com.example.orchestrateur.client;

import java.time.LocalDate;

public record HotelReservationResponse(
        Long id, Long chambreId, Long hotelId, String userId,
        LocalDate dateArrivee, LocalDate dateDepart, String statut) {
}
