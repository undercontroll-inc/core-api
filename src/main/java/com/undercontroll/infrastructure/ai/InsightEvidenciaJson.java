package com.undercontroll.infrastructure.ai;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonProperty;
import java.util.Map;

@JsonIgnoreProperties(ignoreUnknown = true)
public record InsightEvidenciaJson(
        @JsonProperty("view") String view,
        @JsonProperty("campos") Map<String, Object> campos
) {
}
