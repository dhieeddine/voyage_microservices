package com.example.orchestrateur.dto;

import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import java.math.BigDecimal;
import java.time.LocalDate;

public record VoyageRequest(
        @NotBlank String titre,
        @NotBlank String destination,
        @NotNull Long volId,
        @NotNull Long hotelId,
        @NotNull Long chambreId,
        @NotNull LocalDate dateArrivee,
        @NotNull LocalDate dateDepart,
        @NotNull @DecimalMin(value = "0.01") BigDecimal prixParPersonne,
        @NotBlank @Pattern(regexp = "[A-Z]{3}") String devise) {
}
