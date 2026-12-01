package com.example.hotels.dto;

import com.example.hotels.domain.TypeChambre;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import java.math.BigDecimal;

public record ChambreRequest(
        @NotBlank String numero,
        @NotNull TypeChambre type,
        @NotNull @DecimalMin(value = "0.01") BigDecimal prixParNuit) {
}
