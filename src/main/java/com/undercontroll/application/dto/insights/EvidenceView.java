package com.undercontroll.application.dto.insights;

import java.util.Map;

public record EvidenceView(
        String view,
        Map<String, Object> fields
) {
}
