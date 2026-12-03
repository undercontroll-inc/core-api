package com.undercontroll.presentation.rest.response.dashboard;

import java.util.List;

public record RevenueEvolutionResponse(
        List<RevenueEvolutionResponseDataPoint> dataPoints
) {
    
}
