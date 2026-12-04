package com.undercontroll.application.usecase.stockimport;

import com.undercontroll.domain.model.stockimport.StockImportStatus;
import com.undercontroll.domain.exception.StockImportInvalidStateException;
import com.undercontroll.domain.exception.StockImportNotFoundException;
import com.undercontroll.application.port.out.StockImportDispatchGateway;
import com.undercontroll.domain.repository.StockImportRepository;
import com.undercontroll.domain.model.stockimport.StockImport;
import com.undercontroll.application.dto.stockimport.StockImportResult;
import com.undercontroll.application.port.in.stockimport.RetryStockImportUseCase;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import java.time.Clock;

@Service
@RequiredArgsConstructor
public class RetryStockImportService implements RetryStockImportUseCase {

    private final StockImportRepository stockImportGateway;
    private final StockImportDispatchGateway stockImportDispatcher;
    private final Clock clock;

    @Override
    public StockImportResult execute(Long importId) {
        return StockImportResult.fromDomain(retryImport(importId));
    }

    StockImport retryImport(Long importId) {
        StockImport current = stockImportGateway.findById(importId)
                .orElseThrow(() -> new StockImportNotFoundException(importId));
        if (current.status() != StockImportStatus.FAILED || !stockImportGateway.requeue(importId, clock.instant())) {
            throw new StockImportInvalidStateException(importId, current.status(), "retried");
        }
        stockImportDispatcher.dispatch();
        return stockImportGateway.findById(importId).orElseThrow(() -> new StockImportNotFoundException(importId));
    }
}
