package com.undercontroll.application.usecase.insights;

import com.undercontroll.domain.repository.MarketViewRepository;
import com.undercontroll.domain.repository.OrderRepository;
import com.undercontroll.domain.service.market.RepairCatalogFactory;
import com.undercontroll.domain.service.market.RepairCatalogMatcher;
import com.undercontroll.domain.model.market.MarketCategorySummary;
import com.undercontroll.domain.model.market.RepairCatalogItem;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;
import java.time.Clock;
import java.time.LocalDate;
import java.util.List;
import com.undercontroll.domain.model.insight.InsightMarketData;

@Component
@RequiredArgsConstructor
public class InsightMarketDataLoader {

    private final MarketViewRepository marketViewGateway;
    private final OrderRepository orderGateway;
    private final Clock clock;

    public InsightMarketData load(String bucketKey, int repairCatalogDays) {
        List<MarketCategorySummary> categories = marketViewGateway.findCategorySummary(bucketKey);
        List<RepairCatalogItem> catalog = RepairCatalogFactory.fromRows(
                orderGateway.getRepairCatalog(LocalDate.now(clock).minusDays(repairCatalogDays)),
                categories
        );
        return new InsightMarketData(
                bucketKey,
                catalog,
                categories,
                marketViewGateway.findPriceMovements(bucketKey),
                marketViewGateway.findStockOpportunities(bucketKey),
                marketViewGateway.findRisingProductsHighConfidence(),
                marketViewGateway.findBrandMomentum(bucketKey),
                marketViewGateway.findPriceDispersion(),
                marketViewGateway.findUncoveredCategories(bucketKey, RepairCatalogMatcher.clientDomainIds(catalog))
        );
    }
}
