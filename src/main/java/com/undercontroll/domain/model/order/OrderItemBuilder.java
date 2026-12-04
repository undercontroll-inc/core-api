package com.undercontroll.domain.model.order;

import java.time.LocalDateTime;

public final class OrderItemBuilder {
    private Integer id;
    private String imageUrl;
    private String volt;
    private String series;
    private String type;
    private String brand;
    private String model;
    private Double laborValue;
    private LocalDateTime completedAt;

    OrderItemBuilder() {
    }

    public OrderItemBuilder id(final Integer id) {
        this.id = id;
        return this;
    }

    public OrderItemBuilder imageUrl(final String imageUrl) {
        this.imageUrl = imageUrl;
        return this;
    }

    public OrderItemBuilder volt(final String volt) {
        this.volt = volt;
        return this;
    }

    public OrderItemBuilder series(final String series) {
        this.series = series;
        return this;
    }

    public OrderItemBuilder type(final String type) {
        this.type = type;
        return this;
    }

    public OrderItemBuilder brand(final String brand) {
        this.brand = brand;
        return this;
    }

    public OrderItemBuilder model(final String model) {
        this.model = model;
        return this;
    }

    public OrderItemBuilder laborValue(final Double laborValue) {
        this.laborValue = laborValue;
        return this;
    }

    public OrderItemBuilder completedAt(final LocalDateTime completedAt) {
        this.completedAt = completedAt;
        return this;
    }

    public OrderItem build() {
        return new OrderItem(this.id, this.imageUrl, this.volt, this.series, this.type, this.brand, this.model, this.laborValue, this.completedAt);
    }

    @Override
    public java.lang.String toString() {
        return "OrderItemBuilder(id=" + this.id + ", imageUrl=" + this.imageUrl + ", volt=" + this.volt + ", series=" + this.series + ", type=" + this.type + ", brand=" + this.brand + ", model=" + this.model + ", laborValue=" + this.laborValue + ", completedAt=" + this.completedAt + ")";
    }
}
