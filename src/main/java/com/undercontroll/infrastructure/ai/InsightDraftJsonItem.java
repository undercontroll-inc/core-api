package com.undercontroll.infrastructure.ai;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonProperty;

@JsonIgnoreProperties(ignoreUnknown = true)
public record InsightDraftJsonItem(
        @JsonProperty("candidate_id") String candidateId,
        @JsonProperty("text") String text,
        @JsonProperty("action") String action
) {
}
