package com.undercontroll.presentation.rest.request.stockimport;

import com.undercontroll.application.dto.stockimport.StockImportItemAction;
import io.swagger.v3.oas.annotations.media.Schema;
import java.math.BigDecimal;
import com.undercontroll.presentation.rest.response.stockimport.StockImportItemDtoNewComponent;

@Schema(name = "Item")
public record StockImportReviewRequestItem(
        @Schema(description = "Existing item id; null for an item added by hand") Long id,
        String description,
        @Schema(description = "Greater than 0; whole number to confirm") BigDecimal quantity,
        String unit,
        BigDecimal unitPrice,
        StockImportItemAction action,
        @Schema(description = "Required when action is ADD_TO_EXISTING") Integer componentId,
        @Schema(description = "ADD_TO_EXISTING only: set the component price to unitPrice") Boolean updatePrice,
        @Schema(description = "CREATE_NEW only; null uses the description as name") StockImportItemDtoNewComponent newComponent
) {
}
