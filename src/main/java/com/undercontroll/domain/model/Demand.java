package com.undercontroll.domain.model;

import com.undercontroll.domain.model.order.Order;

public class Demand {
    private Integer id;
    private Long quantity;
    private ComponentPart component;
    private Order order;

    public static DemandBuilder builder() {
        return new DemandBuilder();
    }

    public Integer getId() {
        return this.id;
    }

    public Long getQuantity() {
        return this.quantity;
    }

    public ComponentPart getComponent() {
        return this.component;
    }

    public Order getOrder() {
        return this.order;
    }

    public void setId(final Integer id) {
        this.id = id;
    }

    public void setQuantity(final Long quantity) {
        this.quantity = quantity;
    }

    public void setComponent(final ComponentPart component) {
        this.component = component;
    }

    public void setOrder(final Order order) {
        this.order = order;
    }

    public Demand(final Integer id, final Long quantity, final ComponentPart component, final Order order) {
        this.id = id;
        this.quantity = quantity;
        this.component = component;
        this.order = order;
    }

    public Demand() {
    }
}
