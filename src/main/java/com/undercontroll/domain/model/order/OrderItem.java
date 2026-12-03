package com.undercontroll.domain.model.order;

import java.time.LocalDateTime;

public class OrderItem {
    private Integer id;
    private String imageUrl;
    private String volt;
    private String series;
    private String type;
    private String brand;
    private String model;
    private Double laborValue;
    private LocalDateTime completedAt;

    public static OrderItemBuilder builder() {
        return new OrderItemBuilder();
    }

    public Integer getId() {
        return this.id;
    }

    public String getImageUrl() {
        return this.imageUrl;
    }

    public String getVolt() {
        return this.volt;
    }

    public String getSeries() {
        return this.series;
    }

    public String getType() {
        return this.type;
    }

    public String getBrand() {
        return this.brand;
    }

    public String getModel() {
        return this.model;
    }

    public Double getLaborValue() {
        return this.laborValue;
    }

    public LocalDateTime getCompletedAt() {
        return this.completedAt;
    }

    public void setId(final Integer id) {
        this.id = id;
    }

    public void setImageUrl(final String imageUrl) {
        this.imageUrl = imageUrl;
    }

    public void setVolt(final String volt) {
        this.volt = volt;
    }

    public void setSeries(final String series) {
        this.series = series;
    }

    public void setType(final String type) {
        this.type = type;
    }

    public void setBrand(final String brand) {
        this.brand = brand;
    }

    public void setModel(final String model) {
        this.model = model;
    }

    public void setLaborValue(final Double laborValue) {
        this.laborValue = laborValue;
    }

    public void setCompletedAt(final LocalDateTime completedAt) {
        this.completedAt = completedAt;
    }

    public OrderItem() {
    }

    public OrderItem(final Integer id, final String imageUrl, final String volt, final String series, final String type, final String brand, final String model, final Double laborValue, final LocalDateTime completedAt) {
        this.id = id;
        this.imageUrl = imageUrl;
        this.volt = volt;
        this.series = series;
        this.type = type;
        this.brand = brand;
        this.model = model;
        this.laborValue = laborValue;
        this.completedAt = completedAt;
    }
}
