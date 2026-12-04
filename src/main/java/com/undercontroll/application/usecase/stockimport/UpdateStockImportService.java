package com.undercontroll.application.usecase.stockimport;

import com.undercontroll.domain.model.stockimport.StockImportStatus;
import com.undercontroll.domain.exception.StockImportInvalidStateException;
import com.undercontroll.domain.exception.StockImportNotFoundException;
import com.undercontroll.domain.repository.StockImportRepository;
import com.undercontroll.domain.model.stockimport.StockImport;
import com.undercontroll.application.dto.stockimport.StockImportResult;
import com.undercontroll.domain.model.stockimport.StockImportReview;
import com.undercontroll.application.dto.stockimport.ReviewStockImportCommand;
import com.undercontroll.domain.service.stockimport.StockImportReviews;
import com.undercontroll.application.port.in.stockimport.UpdateStockImportUseCase;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.time.Clock;

@Service
@RequiredArgsConstructor
public class UpdateStockImportService implements UpdateStockImportUseCase {

    private final StockImportRepository stockImportGateway;
    private final Clock clock;

    @Override
    @Transactional
    public StockImportResult execute(Long importId, ReviewStockImportCommand review) {
        return StockImportResult.fromDomain(updateImport(importId, review == null ? null : review.toDomain()));
    }

    StockImport updateImport(Long importId, StockImportReview review) {
        StockImport current = stockImportGateway.findByIdForUpdate(importId)
                .orElseThrow(() -> new StockImportNotFoundException(importId));
        if (current.status() != StockImportStatus.READY) {
            throw new StockImportInvalidStateException(importId, current.status(), "updated");
        }
        StockImport reviewed = StockImportReviews.apply(current, review, false);
        return stockImportGateway.save(reviewed.toBuilder().updatedAt(clock.instant()).build());
    }
}
