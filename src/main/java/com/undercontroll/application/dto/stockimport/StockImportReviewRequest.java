package com.undercontroll.application.dto.stockimport;

import io.swagger.v3.oas.annotations.media.Schema;
import java.util.List;

@Schema(description = "Reviewed invoice. Send the full item list; items left out are treated as IGNORE")
public record StockImportReviewRequest(
        StockImportDtoSupplier supplier,
        StockImportReviewRequestInvoice invoice,
        List<StockImportReviewRequestItem> items
) {

}
