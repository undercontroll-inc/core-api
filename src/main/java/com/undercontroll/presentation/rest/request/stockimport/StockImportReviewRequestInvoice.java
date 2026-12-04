package com.undercontroll.presentation.rest.request.stockimport;

import io.swagger.v3.oas.annotations.media.Schema;

import java.time.OffsetDateTime;

@Schema(name = "Invoice")
public record StockImportReviewRequestInvoice(String number, String series, OffsetDateTime issuedAt) {
}
