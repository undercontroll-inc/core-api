package com.undercontroll.application.dto.order;

public enum OrderPhotoKind {
    LABEL, DEVICE, DAMAGE;

    public static OrderPhotoKind fromDomain(com.undercontroll.domain.model.order.OrderPhotoKind value) {
        return value == null ? null : valueOf(value.name());
    }
}
