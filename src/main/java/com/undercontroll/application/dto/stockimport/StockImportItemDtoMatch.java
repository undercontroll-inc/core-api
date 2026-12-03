package com.undercontroll.application.dto.stockimport;

import com.undercontroll.domain.model.stockimport.StockImportMatchType;
import io.swagger.v3.oas.annotations.media.Schema;
import java.util.List;

public record StockImportItemDtoMatch(
        StockImportMatchType type,
        @Schema(description = "Suggested component; null when NONE") Integer componentId,
        double confidence,
        List<StockImportItemDtoCandidate> candidates
) {
}
