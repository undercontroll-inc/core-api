package com.undercontroll.application.port.in.stockimport;

import com.undercontroll.domain.model.stockimport.StockImport;
import com.undercontroll.domain.model.stockimport.StockImportReview;

public interface ConfirmStockImportUseCase {

    StockImport execute(Long importId, StockImportReview review);
}
