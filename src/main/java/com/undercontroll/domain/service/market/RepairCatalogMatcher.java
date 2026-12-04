package com.undercontroll.domain.service.market;

import java.util.HashSet;
import java.util.List;
import java.util.Set;
import com.undercontroll.domain.model.market.MatchCoverage;
import com.undercontroll.domain.model.market.RepairCatalogItem;
import com.undercontroll.domain.model.market.MarketProductCurrent;

public final class RepairCatalogMatcher {

    private RepairCatalogMatcher() {
    }

    public static MatchCoverage coverage(List<MarketProductCurrent> products, List<RepairCatalogItem> catalog) {
        if (products == null || products.isEmpty()) {
            return MatchCoverage.empty();
        }
        RepairCatalogIndex index = index(catalog);
        int exact = 0;
        int brandCategory = 0;
        int category = 0;
        int none = 0;
        for (MarketProductCurrent product : products) {
            switch (index.relation(product.productKey(), product.brandSlug(), product.domainId())) {
                case NIVEL_1_EXATO -> exact++;
                case NIVEL_2_MARCA_CATEGORIA -> brandCategory++;
                case NIVEL_3_CATEGORIA -> category++;
                default -> none++;
            }
        }
        return new MatchCoverage(exact, brandCategory, category, none);
    }

    public static RepairCatalogIndex index(List<RepairCatalogItem> catalog) {
        return RepairCatalogIndex.from(catalog);
    }

    public static Set<String> clientDomainIds(List<RepairCatalogItem> catalog) {
        Set<String> domains = new HashSet<>();
        if (catalog == null) {
            return domains;
        }
        for (RepairCatalogItem item : catalog) {
            if (item.domainId() != null) {
                domains.add(item.domainId());
            }
        }
        return domains;
    }

}
