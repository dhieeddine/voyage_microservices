package com.example.orchestrateur.client;

import com.example.orchestrateur.dto.PaiementDTO;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestHeader;

@FeignClient(name = "paiement", configuration = com.example.orchestrateur.client.config.PaiementFeignConfig.class,
        fallbackFactory = PaiementFallbackFactory.class)
public interface PaiementClient {

    @PostMapping("/api/v1/paiements")
    PaiementDTO payer(
            @RequestBody PaiementRequest request,
            @RequestHeader("Idempotency-Key") String idempotencyKey,
            @RequestHeader("X-Correlation-ID") String correlationId);

    @GetMapping("/api/v1/paiements/{id}")
    PaiementDTO obtenir(
            @PathVariable Long id,
            @RequestHeader("X-Correlation-ID") String correlationId);

    @PostMapping("/api/v1/paiements/{id}/remboursement")
    PaiementDTO rembourser(
            @PathVariable Long id,
            @RequestHeader("X-Correlation-ID") String correlationId);
}
