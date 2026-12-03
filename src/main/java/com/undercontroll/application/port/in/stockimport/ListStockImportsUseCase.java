package com.undercontroll.application.port.in.stockimport;

import com.undercontroll.domain.model.stockimport.StockImportStatus;
import com.undercontroll.domain.model.stockimport.StockImport;
import java.util.List;

public interface ListStockImportsUseCase {

    List<StockImport> execute(StockImportStatus status, Integer limit);
}
