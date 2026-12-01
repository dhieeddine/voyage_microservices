package com.enit.vols.dto;

import com.enit.vols.domain.StatutReservation;
import java.time.LocalDateTime;

public record ReservationVolResponse(
        Long id,
        Long volId,
        String userId,
        Integer nbPlaces,
        StatutReservation statut,
        LocalDateTime dateReservation) {
}
