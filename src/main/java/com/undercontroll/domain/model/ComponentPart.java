package com.undercontroll.domain.model;

import com.undercontroll.domain.exception.InsufficientComponentException;
import java.util.ArrayList;
import java.util.List;

public class ComponentPart {
    private Integer id;
    private String name;
    private String description;
    private String brand;
    private Double price;
    private String supplier;
    private String category;
    private Long quantity;
    private List<Demand> demands;

    public void requireStock(int requiredQuantity) {
        if (quantity < requiredQuantity) {
            throw new InsufficientComponentException(String.format("Insufficient stock for component '%s' (ID: %d). Required: %d, Available: %d", name, id, requiredQuantity, quantity));
        }
    }

    public void decreaseStock(int units) {
        requireStock(units);
        quantity -= units;
    }

    public void increaseStock(int units) {
        quantity += units;
    }

    static List<Demand> defaultDemands() {
        return new ArrayList<>();
    }

    public static ComponentPartBuilder builder() {
        return new ComponentPartBuilder();
    }

    public Integer getId() {
        return this.id;
    }

    public String getName() {
        return this.name;
    }

    public String getDescription() {
        return this.description;
    }

    public String getBrand() {
        return this.brand;
    }

    public Double getPrice() {
        return this.price;
    }

    public String getSupplier() {
        return this.supplier;
    }

    public String getCategory() {
        return this.category;
    }

    public Long getQuantity() {
        return this.quantity;
    }

    public List<Demand> getDemands() {
        return this.demands;
    }

    public void setId(final Integer id) {
        this.id = id;
    }

    public void setName(final String name) {
        this.name = name;
    }

    public void setDescription(final String description) {
        this.description = description;
    }

    public void setBrand(final String brand) {
        this.brand = brand;
    }

    public void setPrice(final Double price) {
        this.price = price;
    }

    public void setSupplier(final String supplier) {
        this.supplier = supplier;
    }

    public void setCategory(final String category) {
        this.category = category;
    }

    public void setQuantity(final Long quantity) {
        this.quantity = quantity;
    }

    public void setDemands(final List<Demand> demands) {
        this.demands = demands;
    }

    public ComponentPart(final Integer id, final String name, final String description, final String brand, final Double price, final String supplier, final String category, final Long quantity, final List<Demand> demands) {
        this.id = id;
        this.name = name;
        this.description = description;
        this.brand = brand;
        this.price = price;
        this.supplier = supplier;
        this.category = category;
        this.quantity = quantity;
        this.demands = demands;
    }

    public ComponentPart() {
        this.demands = ComponentPart.defaultDemands();
    }
}
