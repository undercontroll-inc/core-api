package com.undercontroll.presentation.rest.response.dashboard;



public record TopComponentsResponseComponentUsage(
        Integer componentId,
        String name,
        String brand,
        String category,
        Long totalQuantityUsed
) {
}
