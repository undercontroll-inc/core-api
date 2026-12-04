package com.undercontroll.application.usecase.stockimport;

import com.undercontroll.application.dto.stockimport.StockImportStatus;
import com.undercontroll.domain.repository.StockImportRepository;
import com.undercontroll.application.dto.stockimport.StockImportResult;
import com.undercontroll.application.port.in.stockimport.ListStockImportsUseCase;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import java.util.List;

@Service
@RequiredArgsConstructor
public class ListStockImportsService implements ListStockImportsUseCase {

    static final int DEFAULT_LIMIT = 20;
    static final int MAX_LIMIT = 50;

    private final StockImportRepository stockImportGateway;

    @Override
    public List<StockImportResult> execute(StockImportStatus status, Integer limit) {
        int effective = limit == null ? DEFAULT_LIMIT : Math.clamp(limit, 1, MAX_LIMIT);
        return stockImportGateway.findRecent(status == null ? null : status.toDomain(), effective).stream()
                .map(StockImportResult::fromDomain).toList();
    }
}
