package com.undercontroll.application.dto.component;

public record RegisterComponentCommand(
        String item,
        String description,
        String brand,
        String category,
        Integer quantity,
        Double price,
        String supplier
) {
}
