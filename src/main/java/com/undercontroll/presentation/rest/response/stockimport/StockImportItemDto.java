package com.undercontroll.presentation.rest.response.stockimport;

import com.undercontroll.application.dto.stockimport.StockImportItemAction;
import com.undercontroll.application.dto.stockimport.StockImportItemWarning;
import io.swagger.v3.oas.annotations.media.Schema;
import java.math.BigDecimal;
import java.util.List;

public record StockImportItemDto(
        Long id,
        int lineNumber,
        String supplierCode,
        String description,
        BigDecimal quantity,
        String unit,
        BigDecimal unitPrice,
        BigDecimal total,
        @Schema(description = "Extraction confidence 0..1") double confidence,
        List<StockImportItemWarning> warnings,
        StockImportItemDtoMatch match,
        StockImportItemAction action,
        @Schema(description = "Component chosen for ADD_TO_EXISTING") Integer componentId,
        boolean updatePrice,
        StockImportItemDtoNewComponent newComponent,
        StockImportItemDtoResult result
) {

}
