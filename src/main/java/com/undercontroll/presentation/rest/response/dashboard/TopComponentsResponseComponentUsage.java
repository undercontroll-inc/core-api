package com.undercontroll.presentation.rest.response.dashboard;

import io.swagger.v3.oas.annotations.media.Schema;



@Schema(name = "ComponentUsage")
public record TopComponentsResponseComponentUsage(
        Integer componentId,
        String name,
        String brand,
        String category,
        Long totalQuantityUsed
) {
}
