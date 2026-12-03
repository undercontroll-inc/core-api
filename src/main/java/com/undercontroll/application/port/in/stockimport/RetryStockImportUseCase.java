package com.undercontroll.application.port.in.stockimport;

import com.undercontroll.domain.model.stockimport.StockImport;

public interface RetryStockImportUseCase {

    StockImport execute(Long importId);
}
