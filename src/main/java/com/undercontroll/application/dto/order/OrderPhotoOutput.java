package com.undercontroll.application.dto.order;

import com.undercontroll.domain.model.order.OrderPhotoKind;
import java.time.Instant;

public record OrderPhotoOutput(Long id, OrderPhotoKind kind, String url, Instant createdAt) {
}
