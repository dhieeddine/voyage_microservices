package com.example.paiement.service;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.doAnswer;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import com.example.paiement.domain.StatutIdempotence;
import com.example.paiement.domain.StatutPaiement;
import com.example.paiement.dto.IdempotencySnapshot;
import com.example.paiement.dto.PaiementRequest;
import com.example.paiement.dto.PaiementResult;
import com.example.paiement.dto.PaiementResponse;
import com.example.paiement.exception.BadRequestException;
import com.fasterxml.jackson.databind.ObjectMapper;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.Optional;
import java.util.UUID;
import java.util.concurrent.atomic.AtomicReference;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.http.HttpStatus;

@ExtendWith(MockitoExtension.class)
class PaiementServiceTest {

    @Mock
    private IdempotencyService idempotencyService;

    @Mock
    private PaiementProcessor paiementProcessor;

    @Test
    void memeCleRenvoyeLaMemeReponseSansRetraiterLePaiement() throws Exception {
        ObjectMapper objectMapper = new ObjectMapper().findAndRegisterModules();
        PaiementService service = new PaiementService(idempotencyService, paiementProcessor, objectMapper);
        UUID key = UUID.randomUUID();
        PaiementRequest request = new PaiementRequest(
                "reservation-1", new BigDecimal("125.00"), "TND", "CARTE");
        PaiementResponse original = new PaiementResponse(
                7L, "reservation-1", request.montant(), "TND", StatutPaiement.SUCCESS,
                "CARTE", LocalDateTime.of(2026, 1, 1, 10, 0), LocalDateTime.of(2026, 1, 1, 10, 0));
        AtomicReference<String> requestHash = new AtomicReference<>();
        doAnswer(invocation -> {
            requestHash.set(invocation.getArgument(1));
            return null;
        }).doThrow(new DataIntegrityViolationException("duplicate key"))
                .when(idempotencyService).enregistrerEnCours(any(UUID.class), anyString());
        when(paiementProcessor.traiter(request, key)).thenReturn(new PaiementResult(201, original));
        when(idempotencyService.rechercher(key)).thenAnswer(invocation -> Optional.of(
                new IdempotencySnapshot(requestHash.get(), objectMapper.writeValueAsString(original),
                        201, StatutIdempotence.SUCCESS)));

        var firstResponse = service.creer(key.toString(), request);
        var retryResponse = service.creer(key.toString(), request);

        assertEquals(HttpStatus.CREATED, firstResponse.getStatusCode());
        assertEquals(firstResponse.getBody(), retryResponse.getBody());
        assertEquals(firstResponse.getStatusCode(), retryResponse.getStatusCode());
        verify(paiementProcessor).traiter(request, key);
    }

    @Test
    void cleIdempotenceAbsenteRenvoieUneErreur400() {
        PaiementService service = new PaiementService(
                idempotencyService, paiementProcessor, new ObjectMapper().findAndRegisterModules());

        assertThrows(BadRequestException.class, () -> service.creer(
                null, new PaiementRequest("reservation-1", new BigDecimal("10.00"), "TND", "CARTE")));

        verify(idempotencyService, never()).enregistrerEnCours(any(UUID.class), anyString());
        verify(paiementProcessor, never()).traiter(any(), any(UUID.class));
    }

}
