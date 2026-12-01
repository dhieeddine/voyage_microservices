package com.example.paiement.controller;

import com.example.paiement.dto.PaiementRequest;
import com.example.paiement.dto.PaiementResponse;
import com.example.paiement.service.PaiementService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.enums.ParameterIn;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import jakarta.validation.Valid;
import java.net.URI;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/v1")
public class PaiementController {

    private final PaiementService paiementService;

    public PaiementController(PaiementService paiementService) {
        this.paiementService = paiementService;
    }

    @Operation(summary = "Traiter un paiement idempotent")
    @ApiResponses({
            @ApiResponse(responseCode = "201", description = "Paiement traité"),
            @ApiResponse(responseCode = "400", description = "Clé absente/invalide ou requête invalide",
                    content = @Content(schema = @Schema(implementation = com.example.paiement.dto.ErrorResponse.class))),
            @ApiResponse(responseCode = "402", description = "Paiement refusé",
                    content = @Content(schema = @Schema(implementation = com.example.paiement.dto.ErrorResponse.class))),
            @ApiResponse(responseCode = "409", description = "Paiement en cours ou clé réutilisée différemment")
    })
    @PostMapping("/paiements")
    public ResponseEntity<?> creer(
            @Parameter(name = "Idempotency-Key", in = ParameterIn.HEADER, required = true,
                    description = "UUID unique garantissant l'idempotence de la requête")
            @RequestHeader(name = "Idempotency-Key", required = false) String idempotencyKey,
            @Valid @RequestBody PaiementRequest request) {
        ResponseEntity<?> response = paiementService.creer(idempotencyKey, request);
        if (response.getStatusCode().value() == 201
                && response.getBody() instanceof PaiementResponse paiement) {
            return ResponseEntity.created(URI.create("/api/v1/paiements/" + paiement.id()))
                    .body(paiement);
        }
        return response;
    }

    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Paiement trouvé"),
            @ApiResponse(responseCode = "404", description = "Paiement introuvable")
    })
    @GetMapping("/paiements/{id}")
    public PaiementResponse obtenir(@PathVariable Long id) {
        return paiementService.obtenir(id);
    }

    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Paiement remboursé"),
            @ApiResponse(responseCode = "404", description = "Paiement introuvable"),
            @ApiResponse(responseCode = "409", description = "Paiement non remboursable")
    })
    @PostMapping("/paiements/{id}/remboursement")
    public PaiementResponse rembourser(@PathVariable Long id) {
        return paiementService.rembourser(id);
    }
}
