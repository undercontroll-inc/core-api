package com.undercontroll.application.usecase.insights;

import com.undercontroll.application.dto.insights.EnqueueInsightJobResult;
import com.undercontroll.application.dto.insights.EnqueueInsightJobStatus;
import com.undercontroll.application.port.in.insights.EnqueueInsightJobUseCase;
import com.undercontroll.application.port.out.InsightMetricsGateway;
import com.undercontroll.application.port.out.InsightsLlmGateway;
import com.undercontroll.domain.model.insight.InsightGenerationSettings;
import com.undercontroll.domain.model.insight.InsightJob;
import com.undercontroll.domain.model.insight.InsightJobStatus;
import com.undercontroll.domain.model.insight.NewInsightJob;
import com.undercontroll.domain.model.market.PublishedMarketSnapshot;
import com.undercontroll.domain.repository.InsightJobRepository;
import com.undercontroll.domain.repository.MarketSnapshotRepository;
import java.time.Clock;
import java.time.Instant;
import java.util.Optional;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.ObjectProvider;
import org.springframework.stereotype.Service;

@Slf4j
@Service
@RequiredArgsConstructor
public class EnqueueInsightJobService implements EnqueueInsightJobUseCase {

    private final MarketSnapshotRepository marketSnapshotGateway;
    private final InsightJobRepository insightJobGateway;
    private final ObjectProvider<InsightsLlmGateway> insightsLlmGateway;
    private final InsightGenerationSettings settings;
    private final Clock clock;
    private final InsightMetricsGateway metrics;

    @Override
    public EnqueueInsightJobResult execute(boolean requeueFailed) {
        if (insightsLlmGateway.getIfAvailable() == null) {
            return EnqueueInsightJobResult.disabled();
        }
        Optional<PublishedMarketSnapshot> published = marketSnapshotGateway.findPublished();
        if (published.isEmpty()) {
            return EnqueueInsightJobResult.awaitingData();
        }
        PublishedMarketSnapshot snapshot = published.get();
        metrics.snapshotPublished(snapshot.publishedAt());
        Instant now = clock.instant();
        InsightJob job = insightJobGateway.enqueue(new NewInsightJob(
                snapshot.snapshotId(),
                snapshot.bucketKey(),
                settings.promptVersion(),
                settings.modelConfigHash(),
                settings.provider(),
                settings.model()
        ), now);
        if (requeueFailed && job.status() == InsightJobStatus.FAILED && insightJobGateway.requeue(job.id(), now)) {
            log.info("Requeued failed insight job jobId={} snapshotId={}", job.id(), job.snapshotId());
            job = insightJobGateway.findById(job.id()).orElse(job);
        }
        return new EnqueueInsightJobResult(EnqueueInsightJobStatus.ENQUEUED, job);
    }
}
