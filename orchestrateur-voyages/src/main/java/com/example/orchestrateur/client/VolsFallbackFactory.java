package com.example.orchestrateur.client;

import com.example.orchestrateur.dto.VolDTO;
import feign.FeignException;
import org.springframework.cloud.openfeign.FallbackFactory;
import org.springframework.stereotype.Component;

@Component
public class VolsFallbackFactory implements FallbackFactory<VolsClient> {

    @Override
    public VolsClient create(Throwable cause) {
        return new VolsClient() {
            @Override
            public VolDTO obtenirVol(Long id, String correlationId) {
                throw DownstreamErrors.map("Vols", cause);
            }

            @Override
            public VolReservationResponse reserver(
                    Long volId, VolReservationRequest request, String correlationId) {
                throw DownstreamErrors.map("Vols", cause);
            }

            @Override
            public void annuler(Long id, String correlationId) {
                if (cause instanceof FeignException feignException && feignException.status() == 404) {
                    return;
                }
                throw DownstreamErrors.map("Vols", cause);
            }
        };
    }
}
