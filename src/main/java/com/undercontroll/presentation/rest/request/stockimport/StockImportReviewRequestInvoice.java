package com.undercontroll.presentation.rest.request.stockimport;

import java.time.OffsetDateTime;

public record StockImportReviewRequestInvoice(String number, String series, OffsetDateTime issuedAt) {
}
