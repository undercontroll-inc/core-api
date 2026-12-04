package com.undercontroll.presentation.rest.response.dashboard;

import io.swagger.v3.oas.annotations.media.Schema;



@Schema(name = "ApplianceCount")
public record TopAppliancesResponseApplianceCount(
        String type,
        String brand,
        Long count
) {
}
