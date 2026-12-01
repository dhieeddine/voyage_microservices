package com.example.hotels.dto;

import com.example.hotels.domain.TypeChambre;
import java.math.BigDecimal;

public record ChambreResponse(
        Long id,
        Long hotelId,
        String numero,
        TypeChambre type,
        BigDecimal prixParNuit,
        boolean disponible) {
}
