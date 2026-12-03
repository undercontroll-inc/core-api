package com.undercontroll.application.usecase.insights;

import com.undercontroll.application.dto.insights.RunInsightJobOutcome;
import com.undercontroll.application.port.in.insights.RunInsightJobUseCase;
import com.undercontroll.application.port.out.InsightDraftCodec;
import com.undercontroll.application.port.out.InsightMetricsGateway;
import com.undercontroll.application.port.out.InsightsLlmGateway;
import com.undercontroll.domain.model.insight.InsightContract;
import com.undercontroll.domain.model.insight.InsightGenerationSettings;
import com.undercontroll.domain.model.insight.InsightJob;
import com.undercontroll.domain.model.insight.InsightJobSettings;
import com.undercontroll.domain.model.insight.InsightRetryPolicy;
import com.undercontroll.domain.repository.InsightJobRepository;
import com.undercontroll.domain.repository.MarketSnapshotRepository;
import com.undercontroll.domain.repository.MarketViewRepository;
import com.undercontroll.domain.support.Deadline;
import com.undercontroll.domain.support.Durations;
import com.undercontroll.domain.support.Sleeper;
import java.time.Clock;
import java.time.Duration;
import java.time.Instant;
import java.util.random.RandomGenerator;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.ObjectProvider;
import org.springframework.cache.annotation.CacheEvict;
import org.springframework.stereotype.Service;

@Slf4j
@Service
public class RunInsightJobService implements RunInsightJobUseCase {

    static final int MAX_ERROR_LENGTH = 1000;

    private final InsightJobResources resources;

    public RunInsightJobService(
            MarketSnapshotRepository marketSnapshotGateway,
            MarketViewRepository marketViewGateway,
            InsightMarketDataLoader insightMarketDataLoader,
            InsightJobRepository insightJobGateway,
            InsightDraftCodec insightDraftCodec,
            ObjectProvider<InsightsLlmGateway> insightsLlmGateway,
            InsightGenerationSettings generationSettings,
            InsightJobSettings jobSettings,
            InsightContract contract,
            InsightRetryPolicy retryPolicy,
            Clock clock,
            Sleeper sleeper,
            RandomGenerator random,
            InsightMetricsGateway metrics
    ) {
        this.resources = new InsightJobResources(
                marketSnapshotGateway, marketViewGateway, insightMarketDataLoader, insightJobGateway,
                insightDraftCodec, insightsLlmGateway, generationSettings, jobSettings, contract,
                retryPolicy, clock, sleeper, random, metrics);
    }

    @Override
    @CacheEvict(value = "marketInsights", allEntries = true)
    public RunInsightJobOutcome execute(InsightJob job, String owner) {
        long started = System.nanoTime();
        Deadline deadline = Deadline.after(resources.jobSettings().deadline());
        InsightJobRun run = new InsightJobRun(resources, job, owner);
        RunInsightJobOutcome outcome = run.execute(deadline);
        resources.metrics().recordJob(outcome.name(), Duration.ofNanos(System.nanoTime() - started));
        log.info("Insight job finished jobId={} snapshotId={} attempt={} outcome={} durationMs={}",
                job.id(), job.snapshotId(), job.attemptCount(), outcome, Durations.millisSince(started));
        return outcome;
    }

}
