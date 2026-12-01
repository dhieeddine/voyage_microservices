package com.example.orchestrateur.client;

import com.example.orchestrateur.dto.HotelDTO;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestHeader;

@FeignClient(name = "hotels", configuration = com.example.orchestrateur.client.config.HotelsFeignConfig.class,
        fallbackFactory = HotelsFallbackFactory.class)
public interface HotelsClient {

    @GetMapping("/api/v1/hotels/{id}")
    HotelDTO obtenirHotel(@PathVariable Long id, @RequestHeader("X-Correlation-ID") String correlationId);

    @PostMapping("/api/v1/hotels/{hotelId}/reservations")
    HotelReservationResponse reserver(
            @PathVariable Long hotelId,
            @RequestBody HotelReservationRequest request,
            @RequestHeader("X-Correlation-ID") String correlationId);

    @DeleteMapping("/api/v1/reservations-hotel/{id}")
    void annuler(
            @PathVariable Long id,
            @RequestHeader("X-Correlation-ID") String correlationId);
}
