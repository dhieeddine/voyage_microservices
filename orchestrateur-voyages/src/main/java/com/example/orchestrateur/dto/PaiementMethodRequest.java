package com.example.orchestrateur.dto;

import jakarta.validation.constraints.NotBlank;

public record PaiementMethodRequest(@NotBlank String methodePaiement) {
}
