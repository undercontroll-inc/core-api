package com.undercontroll.domain.model.stockimport;

import com.undercontroll.domain.service.text.TextNormalization;
import java.util.Optional;

public final class StockImportKeys {

    static final int MAX_KEY_LENGTH = 255;

    private StockImportKeys() {
    }

    public static Optional<String> supplierKey(String cnpj, String supplierName) {
        String digits = digits(cnpj);
        if (digits != null && digits.length() >= 11) {
            return Optional.of("cnpj:" + digits);
        }
        String name = TextNormalization.normalize(supplierName);
        return name.isEmpty() ? Optional.empty() : Optional.of(TextNormalization.clip("name:" + name, MAX_KEY_LENGTH));
    }

    public static Optional<String> productKey(String supplierCode, String description) {
        String code = TextNormalization.blankToNull(supplierCode);
        if (code != null) {
            return Optional.of(TextNormalization.clip("code:" + code.toLowerCase(java.util.Locale.ROOT), MAX_KEY_LENGTH));
        }
        String normalized = TextNormalization.normalize(description);
        return normalized.isEmpty() ? Optional.empty() : Optional.of(TextNormalization.clip("desc:" + normalized, MAX_KEY_LENGTH));
    }

    public static String digits(String value) {
        if (value == null) {
            return null;
        }
        String digits = value.replaceAll("\\D", "");
        return digits.isEmpty() ? null : digits;
    }
}
