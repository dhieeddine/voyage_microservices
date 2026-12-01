package com.example.paiement.dto;

import com.example.paiement.domain.StatutIdempotence;

public record IdempotencySnapshot(
        String requestHash,
        String responseBody,
        Integer responseStatus,
        StatutIdempotence status) {
}
