package com.undercontroll.application.usecase.insights;

import com.undercontroll.application.port.out.InsightDraftCodec;
import com.undercontroll.application.port.out.InsightMetricsGateway;
import com.undercontroll.application.port.out.InsightsLlmGateway;
import com.undercontroll.domain.model.insight.InsightContract;
import com.undercontroll.domain.model.insight.InsightGenerationSettings;
import com.undercontroll.domain.model.insight.InsightJobSettings;
import com.undercontroll.domain.model.insight.InsightRetryPolicy;
import com.undercontroll.domain.repository.InsightJobRepository;
import com.undercontroll.domain.repository.MarketSnapshotRepository;
import com.undercontroll.domain.repository.MarketViewRepository;
import com.undercontroll.domain.support.Sleeper;
import java.time.Clock;
import java.util.random.RandomGenerator;
import org.springframework.beans.factory.ObjectProvider;

record InsightJobResources(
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
}
