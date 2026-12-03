package com.undercontroll.application.dto.stockimport;

import io.swagger.v3.oas.annotations.media.Schema;
import java.math.BigDecimal;
import java.time.OffsetDateTime;

public record StockImportDtoInvoice(
        String number,
        String series,
        OffsetDateTime issuedAt,
        @Schema(description = "44-digit chave de acesso") String accessKey,
        BigDecimal total
) {
}
