package com.example.orchestrateur.client;

import com.example.orchestrateur.dto.PaiementDTO;
import org.springframework.cloud.openfeign.FallbackFactory;
import org.springframework.stereotype.Component;

@Component
public class PaiementFallbackFactory implements FallbackFactory<PaiementClient> {

    @Override
    public PaiementClient create(Throwable cause) {
        return new PaiementClient() {
            @Override
            public PaiementDTO payer(
                    PaiementRequest request, String idempotencyKey, String correlationId) {
                throw DownstreamErrors.map("Paiement", cause);
            }

            @Override
            public PaiementDTO obtenir(Long id, String correlationId) {
                throw DownstreamErrors.map("Paiement", cause);
            }

            @Override
            public PaiementDTO rembourser(Long id, String correlationId) {
                throw DownstreamErrors.map("Paiement", cause);
            }
        };
    }
}
