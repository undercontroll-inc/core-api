package com.undercontroll.application.dto.insights;

import com.undercontroll.domain.model.insight.InsightReadState;
import com.undercontroll.domain.model.insight.InsightsPayload;
import java.time.Instant;

public record GetMarketInsightsResult(
        InsightReadState state,
        String requestedBucketKey,
        Instant snapshotPublishedAt,
        String availableBucketKey,
        Instant generatedAt,
        String failureReason,
        InsightsPayload payload
) {

    public static GetMarketInsightsResult awaitingData() {
        return new GetMarketInsightsResult(InsightReadState.AWAITING_DATA, null, null, null, null, null, null);
    }
}
