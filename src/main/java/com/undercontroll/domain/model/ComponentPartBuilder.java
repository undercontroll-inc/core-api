package com.undercontroll.domain.model;

import java.util.List;

public final class ComponentPartBuilder {
    private Integer id;
    private String name;
    private String description;
    private String brand;
    private Double price;
    private String supplier;
    private String category;
    private Long quantity;
    private boolean demandsSet;
    private List<Demand> demandsValue;

    ComponentPartBuilder() {
    }

    public ComponentPartBuilder id(final Integer id) {
        this.id = id;
        return this;
    }

    public ComponentPartBuilder name(final String name) {
        this.name = name;
        return this;
    }

    public ComponentPartBuilder description(final String description) {
        this.description = description;
        return this;
    }

    public ComponentPartBuilder brand(final String brand) {
        this.brand = brand;
        return this;
    }

    public ComponentPartBuilder price(final Double price) {
        this.price = price;
        return this;
    }

    public ComponentPartBuilder supplier(final String supplier) {
        this.supplier = supplier;
        return this;
    }

    public ComponentPartBuilder category(final String category) {
        this.category = category;
        return this;
    }

    public ComponentPartBuilder quantity(final Long quantity) {
        this.quantity = quantity;
        return this;
    }

    public ComponentPartBuilder demands(final List<Demand> demands) {
        this.demandsValue = demands;
        demandsSet = true;
        return this;
    }

    public ComponentPart build() {
        List<Demand> demandsValue = this.demandsValue;
        if (!this.demandsSet) demandsValue = ComponentPart.defaultDemands();
        return new ComponentPart(this.id, this.name, this.description, this.brand, this.price, this.supplier, this.category, this.quantity, demandsValue);
    }

    @Override
    public java.lang.String toString() {
        return "ComponentPartBuilder(id=" + this.id + ", name=" + this.name + ", description=" + this.description + ", brand=" + this.brand + ", price=" + this.price + ", supplier=" + this.supplier + ", category=" + this.category + ", quantity=" + this.quantity + ", demandsValue=" + this.demandsValue + ")";
    }
}
