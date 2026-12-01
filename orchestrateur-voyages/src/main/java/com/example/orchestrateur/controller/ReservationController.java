package com.example.orchestrateur.controller;

import com.example.orchestrateur.domain.StatutReservation;
import com.example.orchestrateur.dto.PaiementDTO;
import com.example.orchestrateur.dto.PaiementMethodRequest;
import com.example.orchestrateur.dto.ReservationRequest;
import com.example.orchestrateur.dto.ReservationResponse;
import com.example.orchestrateur.dto.ReservationStatusRequest;
import com.example.orchestrateur.exception.BadRequestException;
import com.example.orchestrateur.service.ReservationStateService;
import com.example.orchestrateur.service.VoyageService;
import com.example.orchestrateur.saga.SagaOrchestrator;
import jakarta.validation.Valid;
import java.util.UUID;
import org.springframework.http.ResponseEntity;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/v1")
public class ReservationController {

    private final SagaOrchestrator sagaOrchestrator;
    private final ReservationStateService reservationStateService;

    public ReservationController(SagaOrchestrator sagaOrchestrator,
                                 ReservationStateService reservationStateService) {
        this.sagaOrchestrator = sagaOrchestrator;
        this.reservationStateService = reservationStateService;
    }

    @PostMapping("/voyages/{id}/reservations")
    public ResponseEntity<ReservationResponse> reserver(
            @PathVariable Long id,
            @Valid @RequestBody ReservationRequest request,
            @AuthenticationPrincipal Jwt jwt,
            @RequestHeader("X-Correlation-ID") String correlationId) {
        String userId = resolveUserId(jwt, request.userId());
        ReservationResponse response = sagaOrchestrator.reserver(id, request, userId, correlationId);
        return ResponseEntity.created(java.net.URI.create("/api/v1/reservations/" + response.id()))
                .body(response);
    }

    @GetMapping("/reservations/{id}")
    public ReservationResponse obtenir(
            @PathVariable UUID id,
            @AuthenticationPrincipal Jwt jwt,
            @RequestParam(required = false) String userId) {
        return VoyageService.toResponse(
                reservationStateService.obtenirPourUtilisateur(id, resolveUserId(jwt, userId)));
    }

    @PostMapping("/reservations/{id}/paiement")
    public PaiementDTO payer(
            @PathVariable UUID id,
            @Valid @RequestBody PaiementMethodRequest request,
            @AuthenticationPrincipal Jwt jwt,
            @RequestParam(required = false) String userId,
            @RequestHeader("X-Correlation-ID") String correlationId) {
        return sagaOrchestrator.payerReservation(
                id, resolveUserId(jwt, userId), request.methodePaiement(), correlationId);
    }

    @PatchMapping("/reservations/{id}")
    public ReservationResponse annuler(
            @PathVariable UUID id,
            @Valid @RequestBody ReservationStatusRequest request,
            @AuthenticationPrincipal Jwt jwt,
            @RequestParam(required = false) String userId,
            @RequestHeader("X-Correlation-ID") String correlationId) {
        String owner = resolveUserId(jwt, userId);
        reservationStateService.obtenirPourUtilisateur(id, owner);
        if (request.statut() != StatutReservation.ANNULEE) {
            throw new BadRequestException("Seul le statut ANNULEE est accepté");
        }
        return sagaOrchestrator.annuler(id, correlationId);
    }

    private static String resolveUserId(Jwt jwt, String developmentUserId) {
        String userId = jwt == null ? developmentUserId : jwt.getSubject();
        if (userId == null || userId.isBlank()) {
            throw new BadRequestException(
                    "Un JWT utilisateur est requis (ou userId dans le profil de développement)");
        }
        return userId;
    }
}
