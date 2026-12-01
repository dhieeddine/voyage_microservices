package com.example.orchestrateur.dto;

import java.time.LocalDateTime;

public record VolDTO(
        Long id,
        String numeroVol,
        String depart,
        String destination,
        LocalDateTime dateDepart,
        LocalDateTime dateArrivee,
        Double prix,
        Integer placesDisponibles,
        Long version) {
}
