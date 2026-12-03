package com.undercontroll.domain.model.stockimport;



public record InvoiceFile(byte[] content, String mimeType, StockImportSourceType sourceType) {
}
