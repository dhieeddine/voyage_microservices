package com.example.paiement.service;

import com.example.paiement.domain.IdempotencyKey;
import com.example.paiement.dto.IdempotencySnapshot;
import com.example.paiement.repository.IdempotencyKeyRepository;
import java.util.Optional;
import java.util.UUID;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;

@Service
public class IdempotencyService {

    private final IdempotencyKeyRepository repository;

    public IdempotencyService(IdempotencyKeyRepository repository) {
        this.repository = repository;
    }

    @Transactional(propagation = Propagation.REQUIRES_NEW)
    public void enregistrerEnCours(UUID key, String requestHash) {
        repository.saveAndFlush(new IdempotencyKey(key, requestHash));
    }

    @Transactional(readOnly = true)
    public Optional<IdempotencySnapshot> rechercher(UUID key) {
        return repository.findByKey(key)
                .map(record -> new IdempotencySnapshot(
                        record.getRequestHash(),
                        record.getResponseBody(),
                        record.getResponseStatus(),
                        record.getStatus()));
    }
}
