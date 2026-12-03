package com.undercontroll.application.port.in.stockimport;

import com.undercontroll.domain.model.stockimport.StockImport;

public interface GetStockImportUseCase {

    StockImport execute(Long importId);
}
