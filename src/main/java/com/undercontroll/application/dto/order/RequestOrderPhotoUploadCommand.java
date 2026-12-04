package com.undercontroll.application.dto.order;



public record RequestOrderPhotoUploadCommand(Integer orderId, OrderPhotoKind kind, String contentType, Long sizeBytes) {
}
