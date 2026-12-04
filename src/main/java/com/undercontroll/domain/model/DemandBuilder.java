package com.undercontroll.domain.model;

import com.undercontroll.domain.model.order.Order;

public final class DemandBuilder {
    private Integer id;
    private Long quantity;
    private ComponentPart component;
    private Order order;

    DemandBuilder() {
    }

    public DemandBuilder id(final Integer id) {
        this.id = id;
        return this;
    }

    public DemandBuilder quantity(final Long quantity) {
        this.quantity = quantity;
        return this;
    }

    public DemandBuilder component(final ComponentPart component) {
        this.component = component;
        return this;
    }

    public DemandBuilder order(final Order order) {
        this.order = order;
        return this;
    }

    public Demand build() {
        return new Demand(this.id, this.quantity, this.component, this.order);
    }

    @Override
    public java.lang.String toString() {
        return "DemandBuilder(id=" + this.id + ", quantity=" + this.quantity + ", component=" + this.component + ", order=" + this.order + ")";
    }
}
