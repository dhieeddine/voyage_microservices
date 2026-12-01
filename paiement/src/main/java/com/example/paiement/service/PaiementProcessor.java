package com.example.paiement.service;

import com.example.paiement.domain.IdempotencyKey;
import com.example.paiement.domain.Paiement;
import com.example.paiement.domain.StatutIdempotence;
import com.example.paiement.domain.StatutPaiement;
import com.example.paiement.dto.ErrorResponse;
import com.example.paiement.dto.PaiementRequest;
import com.example.paiement.dto.PaiementResult;
import com.example.paiement.dto.PaiementResponse;
import com.example.paiement.exception.IdempotencyConflictException;
import com.example.paiement.exception.ResourceNotFoundException;
import com.example.paiement.repository.IdempotencyKeyRepository;
import com.example.paiement.repository.PaiementRepository;
import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import java.math.BigDecimal;
import java.time.Instant;
import java.time.LocalDateTime;
import java.util.UUID;
import org.slf4j.MDC;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class PaiementProcessor {

    private static final BigDecimal PLAFOND = new BigDecimal("10000");

    private final PaiementRepository paiementRepository;
    private final IdempotencyKeyRepository idempotencyKeyRepository;
    private final ObjectMapper objectMapper;

    public PaiementProcessor(PaiementRepository paiementRepository,
                             IdempotencyKeyRepository idempotencyKeyRepository,
                             ObjectMapper objectMapper) {
        this.paiementRepository = paiementRepository;
        this.idempotencyKeyRepository = idempotencyKeyRepository;
        this.objectMapper = objectMapper;
    }

    @Transactional
    public PaiementResult traiter(PaiementRequest request, UUID key) {
        simulerLatence();

        IdempotencyKey idempotencyRecord = idempotencyKeyRepository.findByKeyForUpdate(key)
                .orElseThrow(() -> new IllegalStateException("Clé d'idempotence absente"));
        if (idempotencyRecord.getStatus() != StatutIdempotence.PENDING) {
            throw new IdempotencyConflictException("La clé d'idempotence est déjà traitée");
        }

        LocalDateTime now = LocalDateTime.now();
        boolean refused = request.montant().compareTo(PLAFOND) > 0;
        StatutPaiement status = refused ? StatutPaiement.FAILED : StatutPaiement.SUCCESS;
        Paiement paiement = paiementRepository.saveAndFlush(new Paiement(
                request.reservationId(),
                request.montant(),
                request.devise(),
                status,
                request.methodePaiement(),
                now,
                now,
                key));
        PaiementResponse response = toResponse(paiement);
        int responseStatus = refused ? 402 : 201;
        Object responseBody = refused
                ? new ErrorResponse("PAYMENT_REFUSED", "Plafond dépassé",
                        MDC.get("correlationId"), Instant.now())
                : response;
        idempotencyRecord.complete(
                refused ? StatutIdempotence.FAILED : StatutIdempotence.SUCCESS,
                serialize(responseBody),
                responseStatus);
        return new PaiementResult(responseStatus, responseBody);
    }

    @Transactional(readOnly = true)
    public PaiementResponse obtenir(Long id) {
        return paiementRepository.findById(id)
                .map(PaiementProcessor::toResponse)
                .orElseThrow(() -> new ResourceNotFoundException("Paiement", id));
    }

    @Transactional
    public PaiementResponse rembourser(Long id) {
        Paiement paiement = paiementRepository.findByIdForUpdate(id)
                .orElseThrow(() -> new ResourceNotFoundException("Paiement", id));
        if (paiement.getStatut() == StatutPaiement.REFUNDED) {
            return toResponse(paiement);
        }
        if (paiement.getStatut() != StatutPaiement.SUCCESS) {
            throw new IdempotencyConflictException(
                    "Seul un paiement réussi peut être remboursé");
        }
        paiement.setStatut(StatutPaiement.REFUNDED);
        paiement.setDateTraitement(LocalDateTime.now());
        return toResponse(paiement);
    }

    @Transactional
    public PaiementResponse forcerEchec(Long id) {
        Paiement paiement = paiementRepository.findByIdForUpdate(id)
                .orElseThrow(() -> new ResourceNotFoundException("Paiement", id));
        if (paiement.getStatut() == StatutPaiement.REFUNDED) {
            throw new IdempotencyConflictException("Un paiement remboursé ne peut pas être forcé en échec");
        }
        paiement.setStatut(StatutPaiement.FAILED);
        paiement.setDateTraitement(LocalDateTime.now());
        return toResponse(paiement);
    }

    private String serialize(Object response) {
        try {
            return objectMapper.writeValueAsString(response);
        } catch (JsonProcessingException exception) {
            throw new IllegalStateException("Impossible de sérialiser la réponse du paiement", exception);
        }
    }

    private static PaiementResponse toResponse(Paiement paiement) {
        return new PaiementResponse(
                paiement.getId(),
                paiement.getReservationId(),
                paiement.getMontant(),
                paiement.getDevise(),
                paiement.getStatut(),
                paiement.getMethodePaiement(),
                paiement.getDateCreation(),
                paiement.getDateTraitement());
    }

    private static void simulerLatence() {
        try {
            Thread.sleep(200);
        } catch (InterruptedException exception) {
            Thread.currentThread().interrupt();
            throw new IllegalStateException("Traitement du paiement interrompu", exception);
        }
    }
}
