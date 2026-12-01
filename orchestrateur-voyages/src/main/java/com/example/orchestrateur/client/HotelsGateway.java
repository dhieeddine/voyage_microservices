package com.example.orchestrateur.client;

import com.example.orchestrateur.dto.HotelDTO;
import io.github.resilience4j.circuitbreaker.annotation.CircuitBreaker;
import io.github.resilience4j.retry.annotation.Retry;
import org.springframework.stereotype.Service;

@Service
public class HotelsGateway {

    private final HotelsClient client;

    public HotelsGateway(HotelsClient client) {
        this.client = client;
    }

    @Retry(name = "hotels")
    @CircuitBreaker(name = "hotels", fallbackMethod = "hotelFallback")
    public HotelDTO obtenir(Long id, String correlationId) {
        return client.obtenirHotel(id, correlationId);
    }

    @Retry(name = "hotels")
    @CircuitBreaker(name = "hotels", fallbackMethod = "reservationFallback")
    public HotelReservationResponse reserver(
            Long hotelId, HotelReservationRequest request, String correlationId) {
        return client.reserver(hotelId, request, correlationId);
    }

    @Retry(name = "hotels")
    @CircuitBreaker(name = "hotels", fallbackMethod = "annulationFallback")
    public void annuler(Long id, String correlationId) {
        client.annuler(id, correlationId);
    }

    private HotelDTO hotelFallback(Long id, String correlationId, Throwable cause) {
        throw DownstreamErrors.map("Hôtels", cause);
    }

    private HotelReservationResponse reservationFallback(
            Long hotelId, HotelReservationRequest request, String correlationId, Throwable cause) {
        throw DownstreamErrors.map("Hôtels", cause);
    }

    private void annulationFallback(Long id, String correlationId, Throwable cause) {
        throw DownstreamErrors.map("Hôtels", cause);
    }
}
