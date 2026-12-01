package com.example.paiement.service;

import com.example.paiement.domain.StatutIdempotence;
import com.example.paiement.dto.ErrorResponse;
import com.example.paiement.dto.IdempotencySnapshot;
import com.example.paiement.dto.PaiementRequest;
import com.example.paiement.dto.PaiementResult;
import com.example.paiement.dto.PaiementResponse;
import com.example.paiement.exception.BadRequestException;
import com.example.paiement.exception.IdempotencyConflictException;
import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.util.HexFormat;
import java.util.UUID;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;

@Service
public class PaiementService {

    private final IdempotencyService idempotencyService;
    private final PaiementProcessor paiementProcessor;
    private final ObjectMapper objectMapper;

    public PaiementService(IdempotencyService idempotencyService,
                           PaiementProcessor paiementProcessor,
                           ObjectMapper objectMapper) {
        this.idempotencyService = idempotencyService;
        this.paiementProcessor = paiementProcessor;
        this.objectMapper = objectMapper;
    }

    public ResponseEntity<?> creer(String rawKey, PaiementRequest request) {
        UUID key = parseKey(rawKey);
        String requestHash = hash(request);
        try {
            idempotencyService.enregistrerEnCours(key, requestHash);
        } catch (DataIntegrityViolationException duplicateKey) {
            return rejouer(key, requestHash);
        }

        PaiementResult result = paiementProcessor.traiter(request, key);
        return ResponseEntity.status(result.httpStatus()).body(result.body());
    }

    public PaiementResponse obtenir(Long id) {
        return paiementProcessor.obtenir(id);
    }

    public PaiementResponse rembourser(Long id) {
        return paiementProcessor.rembourser(id);
    }

    public PaiementResponse forcerEchec(Long id) {
        return paiementProcessor.forcerEchec(id);
    }

    private ResponseEntity<?> rejouer(UUID key, String requestHash) {
        IdempotencySnapshot snapshot = idempotencyService.rechercher(key)
                .orElseThrow(() -> new IdempotencyConflictException(
                        "La clé d'idempotence existe mais son résultat est indisponible"));
        if (!snapshot.requestHash().equals(requestHash)) {
            throw new IdempotencyConflictException(
                    "La clé d'idempotence a déjà été utilisée avec une autre requête");
        }
        if (snapshot.status() == StatutIdempotence.PENDING) {
            throw new IdempotencyConflictException("Paiement en cours de traitement");
        }
        if (snapshot.responseBody() == null || snapshot.responseStatus() == null) {
            throw new IdempotencyConflictException("Le résultat idempotent est incomplet");
        }

        try {
            if (snapshot.responseStatus() == 402) {
                ErrorResponse response = objectMapper.readValue(
                        snapshot.responseBody(), ErrorResponse.class);
                return ResponseEntity.status(snapshot.responseStatus()).body(response);
            }
            PaiementResponse response = objectMapper.readValue(snapshot.responseBody(), PaiementResponse.class);
            return ResponseEntity.status(snapshot.responseStatus()).body(response);
        } catch (JsonProcessingException exception) {
            throw new IllegalStateException("Impossible de lire la réponse idempotente persistée", exception);
        }
    }

    private static UUID parseKey(String rawKey) {
        if (rawKey == null || rawKey.isBlank()) {
            throw new BadRequestException("Le header Idempotency-Key est obligatoire");
        }
        try {
            UUID key = UUID.fromString(rawKey);
            if (!key.toString().equalsIgnoreCase(rawKey)) {
                throw new BadRequestException("Le header Idempotency-Key doit être un UUID valide");
            }
            return key;
        } catch (IllegalArgumentException exception) {
            throw new BadRequestException("Le header Idempotency-Key doit être un UUID valide");
        }
    }

    private static String hash(PaiementRequest request) {
        StringBuilder canonicalRequest = new StringBuilder();
        appendField(canonicalRequest, request.reservationId());
        appendField(canonicalRequest, request.montant().stripTrailingZeros().toPlainString());
        appendField(canonicalRequest, request.devise());
        appendField(canonicalRequest, request.methodePaiement());
        try {
            byte[] digest = MessageDigest.getInstance("SHA-256")
                    .digest(canonicalRequest.toString().getBytes(StandardCharsets.UTF_8));
            return HexFormat.of().formatHex(digest);
        } catch (NoSuchAlgorithmException exception) {
            throw new IllegalStateException("SHA-256 n'est pas disponible", exception);
        }
    }

    private static void appendField(StringBuilder target, String value) {
        target.append(value.length()).append(':').append(value);
    }
}
