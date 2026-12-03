package com.undercontroll.infrastructure.ai;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonProperty;
import java.math.BigDecimal;

@JsonIgnoreProperties(ignoreUnknown = true)
public record InvoiceExtractionJsonItem(
        @JsonProperty("supplier_code") String supplierCode,
        @JsonProperty("description") String description,
        @JsonProperty("quantity") BigDecimal quantity,
        @JsonProperty("unit") String unit,
        @JsonProperty("unit_price") BigDecimal unitPrice,
        @JsonProperty("total") BigDecimal total,
        @JsonProperty("confidence") Double confidence
) {
}
