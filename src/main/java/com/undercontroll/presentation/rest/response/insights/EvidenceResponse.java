package com.undercontroll.presentation.rest.response.insights;

import io.swagger.v3.oas.annotations.media.Schema;
import java.util.Map;

public record EvidenceResponse(
        String view,
        @Schema(description = "Metrics of the candidate, by name, exactly as the server computed them")
        Map<String, Object> fields
) {
}
