package com.undercontroll.application.dto.dashboard;

public record TopComponentsResponseComponentUsage(
        Integer componentId,
        String name,
        String brand,
        String category,
        Long totalQuantityUsed
) {
}
