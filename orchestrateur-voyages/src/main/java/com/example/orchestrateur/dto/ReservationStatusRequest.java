package com.example.orchestrateur.dto;

import com.example.orchestrateur.domain.StatutReservation;
import jakarta.validation.constraints.NotNull;

public record ReservationStatusRequest(@NotNull StatutReservation statut) {
}
