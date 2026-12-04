package com.undercontroll.application.dto.order;

public enum OrderActor {
    SHOP, CUSTOMER_LINK;

    public static OrderActor fromDomain(com.undercontroll.domain.model.order.OrderActor value) {
        return value == null ? null : valueOf(value.name());
    }
}
