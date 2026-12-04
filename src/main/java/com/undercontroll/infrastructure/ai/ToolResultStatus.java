package com.undercontroll.infrastructure.ai;

import com.fasterxml.jackson.annotation.JsonProperty;

public enum ToolResultStatus {
    @JsonProperty("ok") OK,
    @JsonProperty("not_found") NOT_FOUND,
    @JsonProperty("unavailable") UNAVAILABLE,
    @JsonProperty("invalid_input") INVALID_INPUT
}
