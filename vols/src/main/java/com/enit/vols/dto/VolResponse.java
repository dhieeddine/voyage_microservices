package com.enit.vols.dto;

import java.time.LocalDateTime;

public record VolResponse(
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
