package com.example.hotels.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import java.time.LocalDate;

public record ReservationHotelRequest(
        @NotNull Long chambreId,
        @NotBlank String userId,
        @NotNull LocalDate dateArrivee,
        @NotNull LocalDate dateDepart) {
}
