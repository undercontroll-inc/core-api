package com.undercontroll.application.usecase.stockimport;

import com.undercontroll.application.port.out.ObjectStorageGateway;
import com.undercontroll.domain.repository.StockImportRepository;
import com.undercontroll.domain.model.stockimport.StockImport;
import com.undercontroll.domain.model.storage.StorageArea;
import java.time.Clock;
import java.time.Duration;
import java.time.Instant;
import com.undercontroll.application.port.in.stockimport.PurgeStockImportFilesUseCase;
import org.springframework.stereotype.Service;
import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class PurgeStockImportFilesService implements PurgeStockImportFilesUseCase {
    static final int PURGE_BATCH = 200;
    private final StockImportRepository stockImportGateway;
    private final ObjectStorageGateway storage;
    private final Clock clock;

    @Override
    public int execute(Duration fileRetention) {
        Instant before = clock.instant().minus(fileRetention);
        int purged = stockImportGateway.purgeLegacyFiles(before);
        for (StockImport stockImport : stockImportGateway.findStoredFilesToPurge(before, PURGE_BATCH)) {
            storage.delete(StorageArea.STOCK_IMPORTS, stockImport.storageKey());
            stockImportGateway.markFilePurged(stockImport.id(), clock.instant());
            purged++;
        }
        return purged;
    }
}
