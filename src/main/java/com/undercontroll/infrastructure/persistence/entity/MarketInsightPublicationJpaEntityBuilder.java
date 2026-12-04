package com.undercontroll.infrastructure.persistence.entity;

import java.time.Instant;
import lombok.Setter;
import lombok.experimental.Accessors;

@Setter
@Accessors(fluent = true, chain = true)
public final class MarketInsightPublicationJpaEntityBuilder {
    private Long id;
    private Long jobId;
    private Long attemptId;
    private Long snapshotId;
    private String bucketKey;
    private String comparisonBucketKey;
    private String payload;
    private String provider;
    private String model;
    private String promptVersion;
    private Instant publishedAt;

    MarketInsightPublicationJpaEntityBuilder() {}

    public MarketInsightPublicationJpaEntity build() {
        return new MarketInsightPublicationJpaEntity(
                id,
                jobId,
                attemptId,
                snapshotId,
                bucketKey,
                comparisonBucketKey,
                payload,
                provider,
                model,
                promptVersion,
                publishedAt);
    }
}
