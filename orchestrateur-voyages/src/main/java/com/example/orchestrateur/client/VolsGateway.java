package com.example.orchestrateur.client;

import com.example.orchestrateur.dto.VolDTO;
import io.github.resilience4j.circuitbreaker.annotation.CircuitBreaker;
import io.github.resilience4j.retry.annotation.Retry;
import org.springframework.stereotype.Service;

@Service
public class VolsGateway {

    private final VolsClient client;

    public VolsGateway(VolsClient client) {
        this.client = client;
    }

    @Retry(name = "vols")
    @CircuitBreaker(name = "vols", fallbackMethod = "volFallback")
    public VolDTO obtenir(Long id, String correlationId) {
        return client.obtenirVol(id, correlationId);
    }

    @Retry(name = "vols")
    @CircuitBreaker(name = "vols", fallbackMethod = "reservationFallback")
    public VolReservationResponse reserver(Long volId, VolReservationRequest request, String correlationId) {
        return client.reserver(volId, request, correlationId);
    }

    @Retry(name = "vols")
    @CircuitBreaker(name = "vols", fallbackMethod = "annulationFallback")
    public void annuler(Long id, String correlationId) {
        client.annuler(id, correlationId);
    }

    private VolDTO volFallback(Long id, String correlationId, Throwable cause) {
        throw DownstreamErrors.map("Vols", cause);
    }

    private VolReservationResponse reservationFallback(
            Long volId, VolReservationRequest request, String correlationId, Throwable cause) {
        throw DownstreamErrors.map("Vols", cause);
    }

    private void annulationFallback(Long id, String correlationId, Throwable cause) {
        throw DownstreamErrors.map("Vols", cause);
    }
}
