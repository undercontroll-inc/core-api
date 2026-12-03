package com.undercontroll.presentation.rest.response.dashboard;

import java.util.List;

public record TopComponentsResponse(
        List<TopComponentsResponseComponentUsage> components
) {
    
}
