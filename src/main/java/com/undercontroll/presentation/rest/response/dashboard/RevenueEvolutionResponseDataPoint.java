package com.undercontroll.presentation.rest.response.dashboard;

import java.time.LocalDate;

public record RevenueEvolutionResponseDataPoint(
        LocalDate date,
        Double revenue,
        Double profit,
        Long orderCount
) {
}
