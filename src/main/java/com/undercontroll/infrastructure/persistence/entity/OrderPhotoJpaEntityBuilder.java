package com.undercontroll.infrastructure.persistence.entity;

import com.undercontroll.domain.model.order.OrderPhotoKind;
import java.time.Instant;
import lombok.Setter;
import lombok.experimental.Accessors;

@Setter
@Accessors(fluent = true, chain = true)
public final class OrderPhotoJpaEntityBuilder {
    private Long id;
    private Integer orderId;
    private OrderPhotoKind kind;
    private String storageKey;
    private String contentType;
    private long size;
    private Instant createdAt;

    OrderPhotoJpaEntityBuilder() {}

    public OrderPhotoJpaEntity build() {
        return new OrderPhotoJpaEntity(
                id,
                orderId,
                kind,
                storageKey,
                contentType,
                size,
                createdAt);
    }
}
