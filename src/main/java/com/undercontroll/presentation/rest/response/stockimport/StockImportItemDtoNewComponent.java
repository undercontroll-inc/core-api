package com.undercontroll.presentation.rest.response.stockimport;

import io.swagger.v3.oas.annotations.media.Schema;



@Schema(name = "NewComponent")
public record StockImportItemDtoNewComponent(String name, String brand, String category, String description) {
}
