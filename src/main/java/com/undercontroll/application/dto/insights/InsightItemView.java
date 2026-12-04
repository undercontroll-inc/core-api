package com.undercontroll.application.dto.insights;


public record InsightItemView(
        String id,
        String type,
        String text,
        String category,
        String categoryName,
        EvidenceView evidence,
        String confidence,
        String repairRelation,
        String suggestedAction
) {
}
