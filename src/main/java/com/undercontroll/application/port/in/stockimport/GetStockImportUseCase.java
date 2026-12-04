package com.undercontroll.application.port.in.stockimport;

import com.undercontroll.application.dto.stockimport.StockImportResult;

public interface GetStockImportUseCase {

    StockImportResult execute(Long importId);
}
