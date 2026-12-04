package com.undercontroll.presentation.rest.response.stockimport;

import io.swagger.v3.oas.annotations.media.Schema;
import java.math.BigDecimal;
import java.time.OffsetDateTime;

@Schema(name = "Invoice")
public record StockImportDtoInvoice(
        String number,
        String series,
        OffsetDateTime issuedAt,
        @Schema(description = "44-digit chave de acesso") String accessKey,
        BigDecimal total
) {
}
