package com.undercontroll.domain.model.order;

import java.time.Instant;

public record OrderPhoto(
        Long id,
        Integer orderId,
        OrderPhotoKind kind,
        String storageKey,
        String contentType,
        long size,
        Instant createdAt
) {
    public static final int MAX_PER_ORDER = 6;
}
