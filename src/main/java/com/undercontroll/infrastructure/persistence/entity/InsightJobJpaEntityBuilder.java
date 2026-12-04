package com.undercontroll.infrastructure.persistence.entity;

import com.undercontroll.domain.model.insight.InsightJobStatus;
import java.time.Instant;
import lombok.Setter;
import lombok.experimental.Accessors;

@Setter
@Accessors(fluent = true, chain = true)
public final class InsightJobJpaEntityBuilder {
    private Long id;
    private Long snapshotId;
    private String bucketKey;
    private String promptVersion;
    private String modelConfigHash;
    private String provider;
    private String model;
    private InsightJobStatus status;
    private Integer attemptCount;
    private String leaseOwner;
    private Instant leaseUntil;
    private Instant nextRunAt;
    private String lastError;
    private Instant createdAt;
    private Instant updatedAt;
    private Instant finishedAt;

    InsightJobJpaEntityBuilder() {}

    public InsightJobJpaEntity build() {
        return new InsightJobJpaEntity(
                id,
                snapshotId,
                bucketKey,
                promptVersion,
                modelConfigHash,
                provider,
                model,
                status,
                attemptCount,
                leaseOwner,
                leaseUntil,
                nextRunAt,
                lastError,
                createdAt,
                updatedAt,
                finishedAt);
    }
}
