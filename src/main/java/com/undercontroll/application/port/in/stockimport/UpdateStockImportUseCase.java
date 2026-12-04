package com.undercontroll.application.port.in.stockimport;

import com.undercontroll.application.dto.stockimport.StockImportResult;
import com.undercontroll.application.dto.stockimport.ReviewStockImportCommand;

public interface UpdateStockImportUseCase {

    StockImportResult execute(Long importId, ReviewStockImportCommand review);
}
