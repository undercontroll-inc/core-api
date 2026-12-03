package com.undercontroll.application.dto.stockimport;

import java.time.OffsetDateTime;

public record StockImportReviewRequestInvoice(String number, String series, OffsetDateTime issuedAt) {
}
