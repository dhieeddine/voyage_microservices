package com.enit.vols.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.PositiveOrZero;
import java.time.LocalDateTime;

public record VolRequest(
        @NotBlank String numeroVol,
        @NotBlank String depart,
        @NotBlank String destination,
        @NotNull LocalDateTime dateDepart,
        @NotNull LocalDateTime dateArrivee,
        @NotNull @PositiveOrZero Double prix,
        @NotNull @PositiveOrZero Integer placesDisponibles) {
}
