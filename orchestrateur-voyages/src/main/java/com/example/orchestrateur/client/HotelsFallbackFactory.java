package com.example.orchestrateur.client;

import com.example.orchestrateur.dto.HotelDTO;
import feign.FeignException;
import org.springframework.cloud.openfeign.FallbackFactory;
import org.springframework.stereotype.Component;

@Component
public class HotelsFallbackFactory implements FallbackFactory<HotelsClient> {

    @Override
    public HotelsClient create(Throwable cause) {
        return new HotelsClient() {
            @Override
            public HotelDTO obtenirHotel(Long id, String correlationId) {
                throw DownstreamErrors.map("Hôtels", cause);
            }

            @Override
            public HotelReservationResponse reserver(
                    Long hotelId, HotelReservationRequest request, String correlationId) {
                throw DownstreamErrors.map("Hôtels", cause);
            }

            @Override
            public void annuler(Long id, String correlationId) {
                if (cause instanceof FeignException feignException && feignException.status() == 404) {
                    return;
                }
                throw DownstreamErrors.map("Hôtels", cause);
            }
        };
    }
}
