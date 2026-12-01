package com.example.hotels.controller;

import com.example.hotels.dto.ReservationHotelRequest;
import com.example.hotels.dto.ReservationHotelResponse;
import com.example.hotels.service.ReservationHotelService;
import jakarta.validation.Valid;
import java.net.URI;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/v1")
public class ReservationHotelController {

    private final ReservationHotelService reservationService;

    public ReservationHotelController(ReservationHotelService reservationService) {
        this.reservationService = reservationService;
    }

    @PostMapping("/hotels/{hotelId}/reservations")
    public ResponseEntity<ReservationHotelResponse> reserver(
            @PathVariable Long hotelId,
            @Valid @RequestBody ReservationHotelRequest request) {
        ReservationHotelResponse response = reservationService.reserver(hotelId, request);
        return ResponseEntity.created(URI.create("/api/v1/reservations-hotel/" + response.id()))
                .body(response);
    }

    @GetMapping("/reservations-hotel/{id}")
    public ReservationHotelResponse obtenir(@PathVariable Long id) {
        return reservationService.obtenir(id);
    }

    @DeleteMapping("/reservations-hotel/{id}")
    public ResponseEntity<Void> annuler(@PathVariable Long id) {
        reservationService.annuler(id);
        return ResponseEntity.noContent().build();
    }
}
