package com.undercontroll.domain.service.market;

import com.undercontroll.domain.model.insight.RepairRelation;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import com.undercontroll.domain.model.market.RepairCatalogItem;

public record RepairCatalogIndex(Set<String> productKeys, Set<String> brandDomains, Set<String> brands, Set<String> domains) {

    static RepairCatalogIndex from(List<RepairCatalogItem> catalog) {
        Set<String> productKeys = new HashSet<>();
        Set<String> brandDomains = new HashSet<>();
        Set<String> brands = new HashSet<>();
        Set<String> domains = new HashSet<>();
        if (catalog == null) {
            return new RepairCatalogIndex(productKeys, brandDomains, brands, domains);
        }
        for (RepairCatalogItem item : catalog) {
            if (item.productKey() != null) {
                productKeys.add(item.productKey());
            }
            if (item.brandSlug() != null) {
                brands.add(item.brandSlug());
            }
            if (item.brandSlug() != null && item.domainId() != null) {
                brandDomains.add(item.brandSlug() + "|" + item.domainId());
            }
            if (item.domainId() != null) {
                domains.add(item.domainId());
            }
        }
        return new RepairCatalogIndex(productKeys, brandDomains, brands, domains);
    }

    public RepairRelation relation(String productKey, String brandSlug, String domainId) {
        if (productKey != null && productKeys.contains(productKey)) {
            return RepairRelation.NIVEL_1_EXATO;
        }
        if (brandSlug != null && domainId != null && brandDomains.contains(brandSlug + "|" + domainId)) {
            return RepairRelation.NIVEL_2_MARCA_CATEGORIA;
        }
        if (domainId != null && domains.contains(domainId)) {
            return RepairRelation.NIVEL_3_CATEGORIA;
        }
        return RepairRelation.SEM_MATCH;
    }

    public RepairRelation brandRelation(String brandSlug) {
        return brandSlug != null && brands.contains(brandSlug)
                ? RepairRelation.NIVEL_2_MARCA_CATEGORIA
                : RepairRelation.SEM_MATCH;
    }
}
