package com.undercontroll.application.port.in.stockimport;

import com.undercontroll.application.dto.stockimport.StockImportResult;
import java.util.UUID;

public interface CreateStockImportUseCase {

    StockImportResult execute(UUID uploadId);
}
