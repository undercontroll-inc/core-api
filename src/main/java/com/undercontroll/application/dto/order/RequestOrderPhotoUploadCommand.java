package com.undercontroll.application.dto.order;

import com.undercontroll.domain.model.order.OrderPhotoKind;

public record RequestOrderPhotoUploadCommand(Integer orderId, OrderPhotoKind kind, String contentType, Long sizeBytes) {
}
