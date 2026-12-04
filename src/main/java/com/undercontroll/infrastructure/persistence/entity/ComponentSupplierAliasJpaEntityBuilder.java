package com.undercontroll.infrastructure.persistence.entity;

import java.time.Instant;
import lombok.Setter;
import lombok.experimental.Accessors;

@Setter
@Accessors(fluent = true, chain = true)
public final class ComponentSupplierAliasJpaEntityBuilder {
    private Long id;
    private String supplierKey;
    private String productKey;
    private Integer componentId;
    private Instant updatedAt;

    ComponentSupplierAliasJpaEntityBuilder() {}

    public ComponentSupplierAliasJpaEntity build() {
        return new ComponentSupplierAliasJpaEntity(
                id,
                supplierKey,
                productKey,
                componentId,
                updatedAt);
    }
}
