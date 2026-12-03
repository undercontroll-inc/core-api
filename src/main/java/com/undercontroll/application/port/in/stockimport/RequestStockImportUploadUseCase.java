package com.undercontroll.application.port.in.stockimport;

import com.undercontroll.domain.storage.UploadTicket;

public interface RequestStockImportUploadUseCase {

    UploadTicket execute(Input input);

    record Input(String contentType, Long sizeBytes, String fileName) {
    }
}
