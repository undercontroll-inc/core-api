package com.undercontroll.application.usecase.analytics;

import com.undercontroll.application.dto.analytics.GetMarketAnalyticsBrandHighlight;
import com.undercontroll.application.dto.analytics.GetMarketAnalyticsCategoryHighlight;
import com.undercontroll.application.dto.analytics.GetMarketAnalyticsResult;
import com.undercontroll.application.port.in.analytics.GetMarketAnalyticsUseCase;
import com.undercontroll.domain.repository.MarketViewRepository;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class GetMarketAnalyticsService implements GetMarketAnalyticsUseCase {

    private static final int TOP_N = 5;

    private final MarketViewRepository marketViewGateway;

    @Override
    @Cacheable(value = "marketAnalytics", key = "'current'", unless = "#result.bucketKey() == null")
    public GetMarketAnalyticsResult execute() {
        return marketViewGateway.findCurrentBucketKey()
                .map(this::build)
                .orElseGet(GetMarketAnalyticsResult::empty);
    }

    private GetMarketAnalyticsResult build(String bucketKey) {
        List<GetMarketAnalyticsBrandHighlight> brands = marketViewGateway.findTopBrands(bucketKey, TOP_N)
                .stream()
                .map(row -> new GetMarketAnalyticsBrandHighlight(
                        row.brandName(),
                        row.brandSlug(),
                        row.productCount() == null ? 0L : row.productCount(),
                        row.bestRank(),
                        row.avgScore()
                ))
                .toList();
        List<GetMarketAnalyticsCategoryHighlight> categories = marketViewGateway.findTopCategories(bucketKey, TOP_N)
                .stream()
                .map(row -> new GetMarketAnalyticsCategoryHighlight(
                        row.domainId(),
                        row.categoryName(),
                        row.productCount() == null ? 0L : row.productCount(),
                        row.avgScore(),
                        row.risingCount()
                ))
                .toList();
        return new GetMarketAnalyticsResult(
                bucketKey,
                marketViewGateway.countCurrentProducts(),
                marketViewGateway.countDistinctBrands(),
                brands,
                categories
        );
    }
}
