package com.undercontroll.domain.model.market;

import java.util.List;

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
