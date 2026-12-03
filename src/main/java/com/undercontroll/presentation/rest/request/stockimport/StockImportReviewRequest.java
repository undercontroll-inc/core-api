package com.undercontroll.presentation.rest.request.stockimport;

import io.swagger.v3.oas.annotations.media.Schema;
import java.util.List;
import com.undercontroll.presentation.rest.response.stockimport.StockImportDtoSupplier;

@Schema(description = "Reviewed invoice. Send the full item list; items left out are treated as IGNORE")
public record StockImportReviewRequest(
        StockImportDtoSupplier supplier,
        StockImportReviewRequestInvoice invoice,
        List<StockImportReviewRequestItem> items
) {

}
