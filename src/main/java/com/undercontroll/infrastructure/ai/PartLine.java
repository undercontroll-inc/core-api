package com.undercontroll.infrastructure.ai;

public record PartLine(
        Integer id,
        String name,
        String brand,
        String category,
        Long quantity,
        Double price,
        String supplier
) {
}
