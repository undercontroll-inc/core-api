package com.undercontroll.application.usecase.analytics;

import com.undercontroll.domain.repository.MarketViewRepository;
import com.undercontroll.application.port.in.analytics.GetMarketAnalyticsUseCase;
import lombok.RequiredArgsConstructor;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.stereotype.Service;
import java.util.List;

@Service
@RequiredArgsConstructor
public class GetMarketAnalyticsService implements GetMarketAnalyticsUseCase {

    private static final int TOP_N = 5;

    private final MarketViewRepository marketViewGateway;

    @Override
    @Cacheable(value = "marketAnalytics", key = "'current'", unless = "#result.bucketKey() == null")
    public Output execute() {
        return marketViewGateway.findCurrentBucketKey()
                .map(this::build)
                .orElseGet(Output::empty);
    }

    private Output build(String bucketKey) {
        List<BrandHighlight> brands = marketViewGateway.findTopBrands(bucketKey, TOP_N)
                .stream()
                .map(row -> new BrandHighlight(
                        row.brandName(),
                        row.brandSlug(),
                        row.productCount() == null ? 0L : row.productCount(),
                        row.bestRank(),
                        row.avgScore()
                ))
                .toList();
        List<CategoryHighlight> categories = marketViewGateway.findTopCategories(bucketKey, TOP_N)
                .stream()
                .map(row -> new CategoryHighlight(
                        row.domainId(),
                        row.categoryName(),
                        row.productCount() == null ? 0L : row.productCount(),
                        row.avgScore(),
                        row.risingCount()
                ))
                .toList();
        return new Output(
                bucketKey,
                marketViewGateway.countCurrentProducts(),
                marketViewGateway.countDistinctBrands(),
                brands,
                categories
        );
    }
}
