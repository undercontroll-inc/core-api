package com.undercontroll.application.dto.stockimport;

public record RequestStockImportUploadCommand(String contentType, Long sizeBytes, String fileName) {
}
