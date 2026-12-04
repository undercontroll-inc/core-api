package com.undercontroll.domain.model.stockimport;

import java.math.BigDecimal;

public record ExtractedItem(
        String supplierCode,
        String description,
        BigDecimal quantity,
        String unit,
        BigDecimal unitPrice,
        BigDecimal total,
        double confidence
) {
}
