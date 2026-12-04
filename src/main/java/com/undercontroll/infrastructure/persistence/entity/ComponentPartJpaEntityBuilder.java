package com.undercontroll.infrastructure.persistence.entity;

import java.util.ArrayList;
import java.util.List;
import lombok.AccessLevel;
import lombok.Setter;
import lombok.experimental.Accessors;

@Setter
@Accessors(fluent = true, chain = true)
public final class ComponentPartJpaEntityBuilder {
    private Integer id;
    private String name;
    private String description;
    private String brand;
    private Double price;
    private String supplier;
    private String category;
    private Long quantity;
    @Setter(AccessLevel.NONE)
    private List<DemandJpaEntity> demands;
    @Setter(AccessLevel.NONE)
    private boolean demandsSet;

    ComponentPartJpaEntityBuilder() {}

    public ComponentPartJpaEntityBuilder demands(List<DemandJpaEntity> value) {
        demands = value;
        demandsSet = true;
        return this;
    }

    public ComponentPartJpaEntity build() {
        return new ComponentPartJpaEntity(
                id,
                name,
                description,
                brand,
                price,
                supplier,
                category,
                quantity,
                demandsSet ? demands : new ArrayList<>());
    }
}
