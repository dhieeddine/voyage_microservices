package com.example.orchestrateur.client;

import com.example.orchestrateur.dto.PaiementDTO;
import io.github.resilience4j.circuitbreaker.annotation.CircuitBreaker;
import io.github.resilience4j.retry.annotation.Retry;
import org.springframework.stereotype.Service;

@Service
public class PaiementGateway {

    private final PaiementClient client;

    public PaiementGateway(PaiementClient client) {
        this.client = client;
    }

    @Retry(name = "paiement")
    @CircuitBreaker(name = "paiement", fallbackMethod = "paiementFallback")
    public PaiementDTO payer(
            PaiementRequest request, String idempotencyKey, String correlationId) {
        return client.payer(request, idempotencyKey, correlationId);
    }

    @Retry(name = "paiement")
    @CircuitBreaker(name = "paiement", fallbackMethod = "paiementIdFallback")
    public PaiementDTO obtenir(Long id, String correlationId) {
        return client.obtenir(id, correlationId);
    }

    @Retry(name = "paiement")
    @CircuitBreaker(name = "paiement", fallbackMethod = "paiementIdFallback")
    public PaiementDTO rembourser(Long id, String correlationId) {
        return client.rembourser(id, correlationId);
    }

    private PaiementDTO paiementFallback(
            PaiementRequest request, String idempotencyKey, String correlationId, Throwable cause) {
        throw DownstreamErrors.map("Paiement", cause);
    }

    private PaiementDTO paiementIdFallback(Long id, String correlationId, Throwable cause) {
        throw DownstreamErrors.map("Paiement", cause);
    }
}
