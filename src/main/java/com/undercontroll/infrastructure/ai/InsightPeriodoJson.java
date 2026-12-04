package com.undercontroll.infrastructure.ai;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonProperty;

@JsonIgnoreProperties(ignoreUnknown = true)
public record InsightPeriodoJson(
        @JsonProperty("bucket_atual") String bucketAtual,
        @JsonProperty("bucket_comparacao") String bucketComparacao
) {
}
