package com.undercontroll.application.dto.insights;

import com.undercontroll.domain.model.insight.InsightJob;

public record EnqueueInsightJobResult(EnqueueInsightJobStatus status, InsightJob job) {

    public static EnqueueInsightJobResult awaitingData() {
        return new EnqueueInsightJobResult(EnqueueInsightJobStatus.AWAITING_DATA, null);
    }

    public static EnqueueInsightJobResult disabled() {
        return new EnqueueInsightJobResult(EnqueueInsightJobStatus.DISABLED, null);
    }
}
