package com.enit.vols.controller;

import com.enit.vols.dto.ReservationVolRequest;
import com.enit.vols.dto.ReservationVolResponse;
import com.enit.vols.service.ReservationVolService;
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
public class ReservationVolController {

    private final ReservationVolService reservationVolService;

    public ReservationVolController(ReservationVolService reservationVolService) {
        this.reservationVolService = reservationVolService;
    }

    @PostMapping("/vols/{volId}/reservations")
    public ResponseEntity<ReservationVolResponse> reserver(
            @PathVariable Long volId,
            @Valid @RequestBody ReservationVolRequest request) {
        ReservationVolResponse response = reservationVolService.reserver(volId, request);
        return ResponseEntity.created(URI.create("/api/v1/reservations-vol/" + response.id()))
                .body(response);
    }

    @GetMapping("/reservations-vol/{id}")
    public ReservationVolResponse obtenirParId(@PathVariable Long id) {
        return reservationVolService.obtenirParId(id);
    }

    @DeleteMapping("/reservations-vol/{id}")
    public ReservationVolResponse annuler(@PathVariable Long id) {
        return reservationVolService.annuler(id);
    }
}
