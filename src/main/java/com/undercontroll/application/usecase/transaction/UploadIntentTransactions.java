package com.undercontroll.application.usecase.transaction;

import com.undercontroll.domain.model.storage.StorageArea;
import com.undercontroll.domain.model.storage.UploadIntent;
import com.undercontroll.domain.repository.UploadIntentRepository;
import java.time.Instant;
import java.util.List;
import java.util.Optional;
import java.util.UUID;
import org.springframework.transaction.annotation.Transactional;

public class UploadIntentTransactions implements UploadIntentRepository {

    private final UploadIntentRepository operations;

    public UploadIntentTransactions(UploadIntentRepository operations) {
        this.operations = operations;
    }

    @Override
    @Transactional
    public UploadIntent save(UploadIntent intent) {
        return operations.save(intent);
    }

    @Override
    @Transactional(readOnly = true)
    public Optional<UploadIntent> findById(UUID id) {
        return operations.findById(id);
    }

    @Override
    @Transactional
    public boolean markCompleted(UUID id, Instant now) {
        return operations.markCompleted(id, now);
    }

    @Override
    @Transactional
    public void markRejected(UUID id, Instant now) {
        operations.markRejected(id, now);
    }

    @Override
    @Transactional(readOnly = true)
    public long countPending(StorageArea area, String reference, Instant now) {
        return operations.countPending(area, reference, now);
    }

    @Override
    @Transactional(readOnly = true)
    public List<UploadIntent> findExpiredPending(Instant before, int limit) {
        return operations.findExpiredPending(before, limit);
    }

    @Override
    @Transactional
    public void delete(UUID id) {
        operations.delete(id);
    }
}
