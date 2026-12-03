package com.undercontroll.application.usecase.stockimport;

import com.undercontroll.domain.exception.StockImportNotFoundException;
import com.undercontroll.domain.repository.StockImportRepository;
import com.undercontroll.domain.model.stockimport.StockImport;
import com.undercontroll.application.port.in.stockimport.GetStockImportUseCase;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class GetStockImportService implements GetStockImportUseCase {

    private final StockImportRepository stockImportGateway;

    @Override
    public StockImport execute(Long importId) {
        return stockImportGateway.findById(importId)
                .orElseThrow(() -> new StockImportNotFoundException(importId));
    }
}
