package com.enit.vols.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;

public record ReservationVolRequest(
        @NotBlank String userId,
        @NotNull @Positive Integer nbPlaces) {
}
