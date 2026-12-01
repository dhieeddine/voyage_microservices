package com.example.hotels.controller;

import com.example.hotels.dto.ChambreRequest;
import com.example.hotels.dto.ChambreResponse;
import com.example.hotels.dto.HotelRequest;
import com.example.hotels.dto.HotelResponse;
import com.example.hotels.service.HotelService;
import jakarta.validation.Valid;
import java.net.URI;
import java.time.LocalDate;
import java.util.List;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/v1/hotels")
public class HotelController {

    private final HotelService hotelService;

    public HotelController(HotelService hotelService) {
        this.hotelService = hotelService;
    }

    @GetMapping
    public List<HotelResponse> rechercher(
            @RequestParam(required = false) String ville,
            @RequestParam(required = false) LocalDate dateArrivee,
            @RequestParam(required = false) LocalDate dateDepart) {
        return hotelService.rechercher(ville, dateArrivee, dateDepart);
    }

    @GetMapping("/{hotelId}")
    public HotelResponse obtenir(@PathVariable Long hotelId) {
        return hotelService.obtenir(hotelId);
    }

    @GetMapping("/{hotelId}/chambres")
    public List<ChambreResponse> chambresDisponibles(
            @PathVariable Long hotelId,
            @RequestParam(required = false) LocalDate dateArrivee,
            @RequestParam(required = false) LocalDate dateDepart) {
        return hotelService.chambresDisponibles(hotelId, dateArrivee, dateDepart);
    }

    @PostMapping
    public ResponseEntity<HotelResponse> creer(@Valid @RequestBody HotelRequest request) {
        HotelResponse response = hotelService.creer(request);
        return ResponseEntity.created(URI.create("/api/v1/hotels/" + response.id())).body(response);
    }

    @PostMapping("/{hotelId}/chambres")
    public ResponseEntity<ChambreResponse> ajouterChambre(
            @PathVariable Long hotelId, @Valid @RequestBody ChambreRequest request) {
        ChambreResponse response = hotelService.ajouterChambre(hotelId, request);
        return ResponseEntity.created(URI.create(
                "/api/v1/hotels/" + hotelId + "/chambres/" + response.id())).body(response);
    }
}
