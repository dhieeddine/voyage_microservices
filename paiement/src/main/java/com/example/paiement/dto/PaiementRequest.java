package com.example.paiement.dto;

import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import java.math.BigDecimal;

public record PaiementRequest(
        @NotBlank String reservationId,
        @NotNull @DecimalMin(value = "0.01") BigDecimal montant,
        @NotBlank @Pattern(regexp = "[A-Z]{3}") String devise,
        @NotBlank String methodePaiement) {
}
