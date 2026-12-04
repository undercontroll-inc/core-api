package com.undercontroll.application.usecase.insights;

import com.undercontroll.application.port.out.InsightDraftCodecGateway;
import com.undercontroll.application.port.out.InsightMetricsGateway;
import com.undercontroll.application.port.out.InsightsLlmGateway;
import com.undercontroll.domain.model.insight.InsightContract;
import com.undercontroll.domain.model.insight.InsightGenerationSettings;
import com.undercontroll.domain.model.insight.InsightJobSettings;
import com.undercontroll.domain.service.insight.InsightRetryPolicy;
import com.undercontroll.domain.repository.InsightJobRepository;
import com.undercontroll.domain.repository.MarketSnapshotRepository;
import com.undercontroll.domain.repository.MarketViewRepository;
import com.undercontroll.application.port.out.Sleeper;
import java.time.Clock;
import java.util.random.RandomGenerator;
import java.util.function.Supplier;

record InsightJobResources(
        MarketSnapshotRepository marketSnapshotGateway,
        MarketViewRepository marketViewGateway,
        InsightMarketDataLoader insightMarketDataLoader,
        InsightJobRepository insightJobGateway,
        InsightDraftCodecGateway insightDraftCodec,
        Supplier<InsightsLlmGateway> insightsLlmGateway,
        InsightGenerationSettings generationSettings,
        InsightJobSettings jobSettings,
        InsightContract contract,
        InsightRetryPolicy retryPolicy,
        Clock clock,
        Sleeper sleeper,
        RandomGenerator random,
        InsightMetricsGateway metrics
) {
}
