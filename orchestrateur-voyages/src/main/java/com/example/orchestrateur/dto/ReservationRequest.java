package com.example.orchestrateur.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;

public record ReservationRequest(
        @NotNull @Positive Integer nbPlaces,
        @NotBlank String methodePaiement,
        String userId) {
}
