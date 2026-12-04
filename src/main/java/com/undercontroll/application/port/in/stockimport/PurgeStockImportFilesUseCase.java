package com.undercontroll.application.port.in.stockimport;

import java.time.Duration;

public interface PurgeStockImportFilesUseCase {
    int execute(Duration fileRetention);
}
