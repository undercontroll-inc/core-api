package com.undercontroll.application.port.in.stockimport;

import com.undercontroll.application.dto.stockimport.StockImportStatus;
import com.undercontroll.application.dto.stockimport.StockImportResult;
import java.util.List;

public interface ListStockImportsUseCase {

    List<StockImportResult> execute(StockImportStatus status, Integer limit);
}
