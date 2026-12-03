package com.undercontroll.application.usecase.insights;

import com.undercontroll.application.dto.insights.GetMarketInsightsResult;
import com.undercontroll.application.port.in.insights.GetMarketInsightsUseCase;
import com.undercontroll.application.port.out.InsightsLlmGateway;
import com.undercontroll.domain.model.insight.InsightJob;
import com.undercontroll.domain.model.insight.InsightReadState;
import com.undercontroll.domain.model.insight.MarketInsightPublication;
import com.undercontroll.domain.model.market.PublishedMarketSnapshot;
import com.undercontroll.domain.repository.InsightJobRepository;
import com.undercontroll.domain.repository.InsightPublicationRepository;
import com.undercontroll.domain.repository.MarketSnapshotRepository;
import java.util.Optional;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.ObjectProvider;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class GetMarketInsightsService implements GetMarketInsightsUseCase {

    static final String INSIGHTS_DISABLED = "INSIGHTS_DISABLED";

    private final MarketSnapshotRepository marketSnapshotGateway;
    private final InsightPublicationRepository insightPublicationGateway;
    private final InsightJobRepository insightJobGateway;
    private final ObjectProvider<InsightsLlmGateway> insightsLlmGateway;

    @Override
    @Cacheable(
            value = "marketInsights",
            key = "'current'",
            unless = "#result.state() != T(com.undercontroll.domain.model.insight.InsightReadState).READY"
    )
    public GetMarketInsightsResult execute() {
        Optional<PublishedMarketSnapshot> published = marketSnapshotGateway.findPublished();
        if (published.isEmpty()) {
            return GetMarketInsightsResult.awaitingData();
        }
        PublishedMarketSnapshot snapshot = published.get();
        Optional<MarketInsightPublication> latest = insightPublicationGateway.findLatest();
        if (latest.filter(publication -> publication.snapshotId() == snapshot.snapshotId()).isPresent()) {
            return output(InsightReadState.READY, snapshot, latest, null);
        }
        Optional<InsightJob> job = insightJobGateway.findLatestForSnapshot(snapshot.snapshotId());
        if (job.filter(InsightJob::active).isPresent()) {
            return output(InsightReadState.GENERATING, snapshot, latest, null);
        }
        if (job.isPresent()) {
            return output(InsightReadState.FAILED, snapshot, latest, reason(job.get().lastError()));
        }
        if (insightsLlmGateway.getIfAvailable() != null) {
            return output(InsightReadState.GENERATING, snapshot, latest, null);
        }
        return latest.isPresent()
                ? output(InsightReadState.STALE, snapshot, latest, null)
                : output(InsightReadState.FAILED, snapshot, latest, INSIGHTS_DISABLED);
    }

    private static GetMarketInsightsResult output(
            InsightReadState state,
            PublishedMarketSnapshot snapshot,
            Optional<MarketInsightPublication> publication,
            String failureReason
    ) {
        return new GetMarketInsightsResult(
                state,
                snapshot.bucketKey(),
                snapshot.publishedAt(),
                publication.map(MarketInsightPublication::bucketKey).orElse(null),
                publication.map(MarketInsightPublication::publishedAt).orElse(null),
                failureReason,
                publication.map(MarketInsightPublication::payload).orElse(null)
        );
    }

    static String reason(String lastError) {
        if (lastError == null || lastError.isBlank()) {
            return null;
        }
        int separator = lastError.indexOf(':');
        return separator > 0 ? lastError.substring(0, separator) : lastError;
    }
}
