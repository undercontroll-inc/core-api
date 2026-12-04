package com.undercontroll.presentation.rest.response.dashboard;

import io.swagger.v3.oas.annotations.media.Schema;

import java.time.LocalDate;

@Schema(name = "DataPoint")
public record RevenueEvolutionResponseDataPoint(
        LocalDate date,
        Double revenue,
        Double profit,
        Long orderCount
) {
}
