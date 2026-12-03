package com.undercontroll.application.port.in.insights;

import com.undercontroll.domain.model.insight.InsightReadState;
import com.undercontroll.domain.model.insight.InsightsPayload;
import java.time.Instant;

public interface GetMarketInsightsUseCase {

    Output execute();

    record Output(
            InsightReadState state,
            String requestedBucketKey,
            Instant snapshotPublishedAt,
            String availableBucketKey,
            Instant generatedAt,
            String failureReason,
            InsightsPayload payload
    ) {

        public static Output awaitingData() {
            return new Output(InsightReadState.AWAITING_DATA, null, null, null, null, null, null);
        }
    }
}
