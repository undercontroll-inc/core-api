package com.undercontroll.application.dto.order;

public enum OrderOutcome {
    REPAIRED, NOT_REPAIRED;

    public static OrderOutcome fromDomain(com.undercontroll.domain.model.order.OrderOutcome value) {
        return value == null ? null : valueOf(value.name());
    }

    public com.undercontroll.domain.model.order.OrderOutcome toDomain() {
        return com.undercontroll.domain.model.order.OrderOutcome.valueOf(name());
    }
}
