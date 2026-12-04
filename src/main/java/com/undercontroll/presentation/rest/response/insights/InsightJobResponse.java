package com.undercontroll.presentation.rest.response.insights;

import com.undercontroll.application.dto.insights.RequestInsightJobResult;

public record InsightJobResponse(
        Long jobId,
        long snapshotId,
        String bucketKey,
        String status,
        int attemptCount,
        String nextRunAt,
        String lastError
) {

    public static InsightJobResponse from(RequestInsightJobResult job) {
        return new InsightJobResponse(
                job.jobId(),
                job.snapshotId(),
                job.bucketKey(),
                job.status(),
                job.attemptCount(),
                job.nextRunAt(),
                job.lastError()
        );
    }
}
