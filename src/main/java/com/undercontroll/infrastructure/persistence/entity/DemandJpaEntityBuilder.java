package com.undercontroll.infrastructure.persistence.entity;

import lombok.Setter;
import lombok.experimental.Accessors;

@Setter
@Accessors(fluent = true, chain = true)
public final class DemandJpaEntityBuilder {
    private Integer id;
    private Long quantity;
    private ComponentPartJpaEntity component;
    private OrderJpaEntity order;

    DemandJpaEntityBuilder() {}

    public DemandJpaEntity build() {
        return new DemandJpaEntity(
                id,
                quantity,
                component,
                order);
    }
}
