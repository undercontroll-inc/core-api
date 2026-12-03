package com.undercontroll.presentation.rest.response.stockimport;

import com.undercontroll.domain.model.stockimport.StockImportFailureReason;
import com.undercontroll.domain.model.stockimport.StockImportSourceType;
import com.undercontroll.domain.model.stockimport.StockImportStage;
import com.undercontroll.domain.model.stockimport.StockImportStatus;
import com.undercontroll.domain.model.stockimport.StockImportWarning;
import io.swagger.v3.oas.annotations.media.Schema;
import java.math.BigDecimal;
import java.time.Instant;
import java.util.List;

@Schema(description = "Invoice import into stock")
public record StockImportDto(
        Long id,
        StockImportStatus status,
        @Schema(description = "Progress while PROCESSING; null otherwise") StockImportStage stage,
        StockImportSourceType sourceType,
        String fileName,
        StockImportFailureReason failureReason,
        String failureMessage,
        StockImportDtoSupplier supplier,
        StockImportDtoInvoice invoice,
        @Schema(description = "Sum of item totals, computed by the server") BigDecimal itemsTotal,
        List<StockImportWarning> warnings,
        Long duplicateOfImportId,
        List<StockImportItemDto> items,
        Instant createdAt,
        Instant updatedAt,
        Instant confirmedAt
) {

}
