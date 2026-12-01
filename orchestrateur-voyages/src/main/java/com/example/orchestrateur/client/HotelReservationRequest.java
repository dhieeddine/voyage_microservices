package com.example.orchestrateur.client;

import java.time.LocalDate;

public record HotelReservationRequest(
        Long chambreId, String userId, LocalDate dateArrivee, LocalDate dateDepart) {
}
