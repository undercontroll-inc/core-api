package com.undercontroll.application.usecase.transaction;

import com.undercontroll.domain.model.stockimport.StockImport;
import com.undercontroll.domain.model.stockimport.StockImportFailureReason;
import com.undercontroll.domain.model.stockimport.StockImportStage;
import com.undercontroll.domain.model.stockimport.StockImportStatus;
import com.undercontroll.domain.repository.StockImportRepository;
import java.time.Instant;
import java.util.List;
import java.util.Optional;
import org.springframework.transaction.annotation.Transactional;

public class StockImportTransactions implements StockImportRepository {

    private final StockImportRepository operations;

    public StockImportTransactions(StockImportRepository operations) {
        this.operations = operations;
    }

    @Override
    @Transactional
    public StockImport create(StockImport stockImport) {
        return operations.create(stockImport);
    }

    @Override
    @Transactional(readOnly = true)
    public Optional<StockImport> findByStorageKey(String storageKey) {
        return operations.findByStorageKey(storageKey);
    }

    @Override
    @Transactional(readOnly = true)
    public Optional<StockImport> findById(Long importId) {
        return operations.findById(importId);
    }

    @Override
    @Transactional
    public Optional<StockImport> findByIdForUpdate(Long importId) {
        return operations.findByIdForUpdate(importId);
    }

    @Override
    @Transactional(readOnly = true)
    public List<StockImport> findRecent(StockImportStatus status, int limit) {
        return operations.findRecent(status, limit);
    }

    @Override
    @Transactional
    public StockImport save(StockImport stockImport) {
        return operations.save(stockImport);
    }

    @Override
    @Transactional(readOnly = true)
    public Optional<byte[]> findLegacyContent(Long importId) {
        return operations.findLegacyContent(importId);
    }

    @Override
    @Transactional(readOnly = true)
    public List<Long> findRunnable(Instant now, int limit) {
        return operations.findRunnable(now, limit);
    }

    @Override
    @Transactional
    public Optional<StockImport> tryAcquire(Long importId, String owner, Instant now, Instant leaseUntil) {
        return operations.tryAcquire(importId, owner, now, leaseUntil);
    }

    @Override
    @Transactional
    public void updateStage(Long importId, String owner, StockImportStage stage, Instant now) {
        operations.updateStage(importId, owner, stage, now);
    }

    @Override
    @Transactional
    public boolean complete(StockImport extracted, String owner, Instant now) {
        return operations.complete(extracted, owner, now);
    }

    @Override
    @Transactional
    public boolean fail(Long importId, String owner, StockImportFailureReason reason, String message, Instant now) {
        return operations.fail(importId, owner, reason, message, now);
    }

    @Override
    @Transactional
    public boolean requeue(Long importId, Instant now) {
        return operations.requeue(importId, now);
    }

    @Override
    @Transactional(readOnly = true)
    public Optional<Long> findConfirmedDuplicate(Long importId, String accessKey, String fileSha256) {
        return operations.findConfirmedDuplicate(importId, accessKey, fileSha256);
    }

    @Override
    @Transactional(readOnly = true)
    public List<StockImport> findStoredFilesToPurge(Instant finishedBefore, int limit) {
        return operations.findStoredFilesToPurge(finishedBefore, limit);
    }

    @Override
    @Transactional
    public void markFilePurged(Long importId, Instant now) {
        operations.markFilePurged(importId, now);
    }

    @Override
    @Transactional
    public int purgeLegacyFiles(Instant finishedBefore) {
        return operations.purgeLegacyFiles(finishedBefore);
    }
}
