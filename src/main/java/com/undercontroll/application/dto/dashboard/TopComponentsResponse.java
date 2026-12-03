package com.undercontroll.application.dto.dashboard;

import java.util.List;

public record TopComponentsResponse(
        List<TopComponentsResponseComponentUsage> components
) {
    
}
