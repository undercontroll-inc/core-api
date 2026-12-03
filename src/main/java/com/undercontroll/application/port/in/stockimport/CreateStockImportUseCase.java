package com.undercontroll.application.port.in.stockimport;

import com.undercontroll.domain.model.stockimport.StockImport;
import java.util.UUID;

public interface CreateStockImportUseCase {

    StockImport execute(UUID uploadId);
}
