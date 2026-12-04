package com.undercontroll.application.usecase.stockimport;

import com.undercontroll.domain.model.stockimport.StockImportStatus;
import com.undercontroll.domain.exception.StockImportInvalidStateException;
import com.undercontroll.domain.exception.StockImportNotFoundException;
import com.undercontroll.domain.repository.StockImportRepository;
import com.undercontroll.domain.model.stockimport.StockImport;
import com.undercontroll.application.port.in.stockimport.CancelStockImportUseCase;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.time.Clock;

@Slf4j
@Service
@RequiredArgsConstructor
public class CancelStockImportService implements CancelStockImportUseCase {

    private final StockImportRepository stockImportGateway;
    private final Clock clock;

    @Override
    @Transactional
    public void execute(Long importId) {
        StockImport current = stockImportGateway.findByIdForUpdate(importId)
                .orElseThrow(() -> new StockImportNotFoundException(importId));
        if (current.status() == StockImportStatus.CANCELED) {
            return;
        }
        if (current.status() == StockImportStatus.CONFIRMED) {
            throw new StockImportInvalidStateException(importId, current.status(), "canceled");
        }
        stockImportGateway.save(current.toBuilder()
                .status(StockImportStatus.CANCELED)
                .stage(null)
                .updatedAt(clock.instant())
                .build());
        log.info("Stock import canceled id={} previousStatus={}", importId, current.status());
    }
}
