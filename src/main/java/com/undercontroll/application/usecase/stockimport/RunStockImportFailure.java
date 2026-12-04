package com.undercontroll.application.usecase.stockimport;

import com.undercontroll.domain.model.stockimport.StockImportFailureReason;

final class RunStockImportFailure extends RuntimeException {

    final StockImportFailureReason reason;

    RunStockImportFailure(StockImportFailureReason reason, String message) {
        super(message);
        this.reason = reason;
    }
}
