package com.example.orchestrateur.client;

public record VolReservationResponse(Long id, Long volId, String userId, Integer nbPlaces, String statut) {
}
