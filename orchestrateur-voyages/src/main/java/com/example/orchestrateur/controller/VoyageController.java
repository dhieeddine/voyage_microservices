package com.example.orchestrateur.controller;

import com.example.orchestrateur.dto.VoyageDTO;
import com.example.orchestrateur.dto.VoyageDetailDTO;
import com.example.orchestrateur.dto.VoyageRequest;
import com.example.orchestrateur.exception.BadRequestException;
import com.example.orchestrateur.service.VoyageService;
import jakarta.validation.Valid;
import java.net.URI;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/v1/voyages")
public class VoyageController {

    private final VoyageService voyageService;

    public VoyageController(VoyageService voyageService) {
        this.voyageService = voyageService;
    }

    @GetMapping
    public Page<VoyageDTO> rechercher(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size,
            @RequestParam(required = false) String destination) {
        if (page < 0 || size < 1 || size > 100) {
            throw new BadRequestException(
                    "page doit être >= 0 et size doit être compris entre 1 et 100");
        }
        return voyageService.rechercher(destination, PageRequest.of(page, size));
    }

    @GetMapping("/{id}")
    public VoyageDetailDTO obtenir(
            @PathVariable Long id,
            @RequestHeader("X-Correlation-ID") String correlationId) {
        return voyageService.obtenirDetail(id, correlationId);
    }

    @PostMapping
    public ResponseEntity<VoyageDTO> creer(
            @Valid @RequestBody VoyageRequest request,
            @RequestHeader("X-Correlation-ID") String correlationId) {
        VoyageDTO response = voyageService.creer(request, correlationId);
        return ResponseEntity.created(URI.create("/api/v1/voyages/" + response.id())).body(response);
    }

    @PutMapping("/{id}")
    public VoyageDTO modifier(
            @PathVariable Long id,
            @Valid @RequestBody VoyageRequest request,
            @RequestHeader("X-Correlation-ID") String correlationId) {
        return voyageService.modifier(id, request, correlationId);
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> supprimer(@PathVariable Long id) {
        voyageService.supprimer(id);
        return ResponseEntity.noContent().build();
    }
}
