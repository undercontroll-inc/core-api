package com.undercontroll.application.usecase.stockimport;

import com.undercontroll.domain.model.stockimport.StockImportStatus;
import com.undercontroll.domain.repository.StockImportRepository;
import com.undercontroll.domain.model.stockimport.StockImport;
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
    public List<StockImport> execute(StockImportStatus status, Integer limit) {
        int effective = limit == null ? DEFAULT_LIMIT : Math.clamp(limit, 1, MAX_LIMIT);
        return stockImportGateway.findRecent(status, effective);
    }
}
