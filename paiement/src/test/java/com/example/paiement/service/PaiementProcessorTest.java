package com.example.paiement.service;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;

import com.example.paiement.domain.IdempotencyKey;
import com.example.paiement.domain.Paiement;
import com.example.paiement.domain.StatutIdempotence;
import com.example.paiement.domain.StatutPaiement;
import com.example.paiement.dto.ErrorResponse;
import com.example.paiement.dto.PaiementRequest;
import com.example.paiement.repository.IdempotencyKeyRepository;
import com.example.paiement.repository.PaiementRepository;
import com.fasterxml.jackson.databind.ObjectMapper;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.Optional;
import java.util.UUID;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class PaiementProcessorTest {

    @Mock
    private PaiementRepository paiementRepository;

    @Mock
    private IdempotencyKeyRepository idempotencyKeyRepository;

    @Test
    void montantSuperieurAuPlafondEstEnregistreCommeRefuse402() {
        UUID key = UUID.randomUUID();
        IdempotencyKey idempotencyKey = new IdempotencyKey(key, "hash");
        when(idempotencyKeyRepository.findByKeyForUpdate(key)).thenReturn(Optional.of(idempotencyKey));
        when(paiementRepository.saveAndFlush(any(Paiement.class)))
                .thenAnswer(invocation -> invocation.getArgument(0));
        PaiementProcessor processor = new PaiementProcessor(
                paiementRepository, idempotencyKeyRepository, new ObjectMapper().findAndRegisterModules());

        var result = processor.traiter(
                new PaiementRequest("reservation-2", new BigDecimal("10000.01"), "TND", "CARTE"), key);

        assertEquals(402, result.httpStatus());
        assertEquals(StatutIdempotence.FAILED, idempotencyKey.getStatus());
        assertEquals(402, idempotencyKey.getResponseStatus());
        assertEquals("Plafond dépassé", ((ErrorResponse) result.body()).message());
    }

    @Test
    void rembourserDeuxFoisNeChangePasUneSecondeFoisLePaiement() {
        Paiement paiement = new Paiement(
                "reservation-3", new BigDecimal("50.00"), "TND", StatutPaiement.SUCCESS,
                "CARTE", LocalDateTime.now(), LocalDateTime.now(), UUID.randomUUID());
        when(paiementRepository.findByIdForUpdate(3L)).thenReturn(Optional.of(paiement));
        PaiementProcessor processor = new PaiementProcessor(
                paiementRepository, idempotencyKeyRepository, new ObjectMapper().findAndRegisterModules());

        var firstRefund = processor.rembourser(3L);
        var repeatedRefund = processor.rembourser(3L);

        assertEquals(StatutPaiement.REFUNDED, paiement.getStatut());
        assertEquals(firstRefund, repeatedRefund);
    }
}
