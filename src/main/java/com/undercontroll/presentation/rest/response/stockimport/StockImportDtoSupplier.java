package com.undercontroll.presentation.rest.response.stockimport;

import io.swagger.v3.oas.annotations.media.Schema;

@Schema(name = "Supplier")
public record StockImportDtoSupplier(
        String name,
        @Schema(description = "CNPJ or CPF, digits only") String cnpj
) {
}
