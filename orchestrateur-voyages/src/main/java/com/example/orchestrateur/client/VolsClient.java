package com.example.orchestrateur.client;

import com.example.orchestrateur.dto.VolDTO;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestHeader;

@FeignClient(name = "vols", configuration = com.example.orchestrateur.client.config.VolsFeignConfig.class,
        fallbackFactory = VolsFallbackFactory.class)
public interface VolsClient {

    @GetMapping("/api/v1/vols/{id}")
    VolDTO obtenirVol(@PathVariable Long id, @RequestHeader("X-Correlation-ID") String correlationId);

    @PostMapping("/api/v1/vols/{volId}/reservations")
    VolReservationResponse reserver(
            @PathVariable Long volId,
            @RequestBody VolReservationRequest request,
            @RequestHeader("X-Correlation-ID") String correlationId);

    @DeleteMapping("/api/v1/reservations-vol/{id}")
    void annuler(
            @PathVariable Long id,
            @RequestHeader("X-Correlation-ID") String correlationId);
}
