package com.undercontroll.presentation.rest.response.insights;

import io.swagger.v3.oas.annotations.media.Schema;

public record InsightItemResponse(
        @Schema(description = "Stable id of the server-computed candidate behind this insight")
        String id,
        String type,
        String text,
        String category,
        String categoryName,
        EvidenceResponse evidence,
        String confidence,
        String repairRelation,
        String suggestedAction
) {
}
