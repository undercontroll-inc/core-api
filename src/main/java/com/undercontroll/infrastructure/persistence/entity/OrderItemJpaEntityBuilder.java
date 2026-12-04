package com.undercontroll.infrastructure.persistence.entity;

import java.time.LocalDateTime;
import lombok.Setter;
import lombok.experimental.Accessors;

@Setter
@Accessors(fluent = true, chain = true)
public final class OrderItemJpaEntityBuilder {
    private Integer id;
    private String imageUrl;
    private String volt;
    private String series;
    private String type;
    private String brand;
    private String model;
    private Double laborValue;
    private LocalDateTime completedAt;

    OrderItemJpaEntityBuilder() {}

    public OrderItemJpaEntity build() {
        return new OrderItemJpaEntity(
                id,
                imageUrl,
                volt,
                series,
                type,
                brand,
                model,
                laborValue,
                completedAt);
    }
}
