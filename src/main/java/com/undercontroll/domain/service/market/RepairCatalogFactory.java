package com.undercontroll.domain.service.market;

import java.util.List;
import com.undercontroll.domain.model.market.MarketSlug;
import com.undercontroll.domain.model.market.RepairCatalogItem;
import com.undercontroll.domain.model.market.MarketCategorySummary;
import com.undercontroll.domain.model.market.ProductKey;
import com.undercontroll.domain.model.market.RepairCatalogRow;

public final class RepairCatalogFactory {

    private RepairCatalogFactory() {
    }

    public static List<RepairCatalogItem> fromRows(List<RepairCatalogRow> rows, List<MarketCategorySummary> categories) {
        if (rows == null || rows.isEmpty()) {
            return List.of();
        }
        return rows.stream()
                .map(row -> new RepairCatalogItem(
                        row.brand(),
                        row.model(),
                        row.type(),
                        row.volume(),
                        MarketSlug.slugify(row.brand()),
                        ProductKey.of(row.brand(), row.model()).map(ProductKey::value).orElse(null),
                        ApplianceTypeDomainMap.resolve(row.type(), categories)
                ))
                .toList();
    }
}
