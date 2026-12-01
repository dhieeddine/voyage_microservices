package com.example.hotels.dto;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

public record HotelRequest(
        @NotBlank String nom,
        @NotBlank String ville,
        @NotBlank String adresse,
        @NotNull @Min(1) @Max(5) Integer etoiles) {
}
