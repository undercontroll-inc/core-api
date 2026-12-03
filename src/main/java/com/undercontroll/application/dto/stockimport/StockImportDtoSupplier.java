package com.undercontroll.application.dto.stockimport;

import io.swagger.v3.oas.annotations.media.Schema;

public record StockImportDtoSupplier(
        String name,
        @Schema(description = "CNPJ or CPF, digits only") String cnpj
) {
}
