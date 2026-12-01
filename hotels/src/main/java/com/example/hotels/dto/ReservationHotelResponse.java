package com.example.hotels.dto;

import com.example.hotels.domain.StatutReservationHotel;
import java.time.LocalDate;

public record ReservationHotelResponse(
        Long id,
        Long chambreId,
        Long hotelId,
        String userId,
        LocalDate dateArrivee,
        LocalDate dateDepart,
        StatutReservationHotel statut) {
}
