package com.undercontroll.application.dto.order;

public enum OrderStatus {
    RECEIVED, AWAITING_APPROVAL, IN_REPAIR, READY_FOR_PICKUP, DELIVERED;

    public static OrderStatus fromDomain(com.undercontroll.domain.model.order.OrderStatus value) {
        return value == null ? null : valueOf(value.name());
    }

    public com.undercontroll.domain.model.order.OrderStatus toDomain() {
        return com.undercontroll.domain.model.order.OrderStatus.valueOf(name());
    }
}
