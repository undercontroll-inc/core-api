package com.undercontroll.application.usecase.transaction;

import com.undercontroll.domain.model.insight.InsightAttempt;
import com.undercontroll.domain.model.insight.InsightJob;
import com.undercontroll.domain.model.insight.MarketInsightPublication;
import com.undercontroll.domain.model.insight.NewInsightJob;
import com.undercontroll.domain.repository.InsightJobRepository;
import com.undercontroll.domain.repository.InsightPublicationRepository;
import java.time.Instant;
import java.util.List;
import java.util.Optional;
import org.springframework.transaction.annotation.Transactional;

public class InsightJobTransactions implements InsightJobRepository, InsightPublicationRepository {

    private final InsightJobRepository insightJobRepository;
    private final InsightPublicationRepository insightPublicationRepository;

    public InsightJobTransactions(InsightJobRepository insightJobRepository, InsightPublicationRepository insightPublicationRepository) {
        this.insightJobRepository = insightJobRepository;
        this.insightPublicationRepository = insightPublicationRepository;
    }

    @Override
    public InsightJob enqueue(NewInsightJob job, Instant now) {
        return insightJobRepository.enqueue(job, now);
    }

    @Override
    @Transactional(readOnly = true)
    public Optional<InsightJob> findById(long jobId) {
        return insightJobRepository.findById(jobId);
    }

    @Override
    @Transactional(readOnly = true)
    public Optional<InsightJob> findLatestForSnapshot(long snapshotId) {
        return insightJobRepository.findLatestForSnapshot(snapshotId);
    }

    @Override
    @Transactional(readOnly = true)
    public List<Long> findRunnable(Instant now, int limit) {
        return insightJobRepository.findRunnable(now, limit);
    }

    @Override
    @Transactional
    public Optional<InsightJob> tryAcquire(long jobId, String owner, Instant now, Instant leaseUntil) {
        return insightJobRepository.tryAcquire(jobId, owner, now, leaseUntil);
    }

    @Override
    @Transactional
    public boolean reschedule(long jobId, String owner, Instant nextRunAt, String error, Instant now) {
        return insightJobRepository.reschedule(jobId, owner, nextRunAt, error, now);
    }

    @Override
    @Transactional
    public boolean fail(long jobId, String owner, String error, Instant now) {
        return insightJobRepository.fail(jobId, owner, error, now);
    }

    @Override
    @Transactional
    public boolean requeue(long jobId, Instant now) {
        return insightJobRepository.requeue(jobId, now);
    }

    @Override
    @Transactional
    public InsightAttempt saveAttempt(InsightAttempt attempt) {
        return insightJobRepository.saveAttempt(attempt);
    }

    @Override
    @Transactional(readOnly = true)
    public Optional<InsightAttempt> findLatestAttempt(long jobId) {
        return insightJobRepository.findLatestAttempt(jobId);
    }

    @Override
    @Transactional
    public MarketInsightPublication publish(MarketInsightPublication publication, String owner, Instant now) {
        return insightJobRepository.publish(publication, owner, now);
    }

    @Override
    @Transactional(readOnly = true)
    public Optional<MarketInsightPublication> findLatest() {
        return insightPublicationRepository.findLatest();
    }
}
