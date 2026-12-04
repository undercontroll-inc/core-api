package com.undercontroll.application.port.in.stockimport;

import com.undercontroll.domain.model.stockimport.StockImport;

public interface RunStockImportUseCase {

    void execute(StockImport leased, String owner);
}
