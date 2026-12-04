package com.undercontroll.domain.model.insight;

import java.util.Map;

public record Evidencia(
        String view,
        Map<String, Object> campos
) {
}
