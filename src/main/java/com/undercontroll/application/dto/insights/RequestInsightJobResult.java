package com.undercontroll.application.dto.insights;

import com.undercontroll.domain.model.insight.InsightJob;

public record RequestInsightJobResult(
        Long jobId,
        long snapshotId,
        String bucketKey,
        String status,
        int attemptCount,
        String nextRunAt,
        String lastError
) {

    public static RequestInsightJobResult from(InsightJob job) {
        return new RequestInsightJobResult(
                job.id(),
                job.snapshotId(),
                job.bucketKey(),
                job.status().name(),
                job.attemptCount(),
                job.nextRunAt() == null ? null : job.nextRunAt().toString(),
                job.lastError()
        );
    }
}
