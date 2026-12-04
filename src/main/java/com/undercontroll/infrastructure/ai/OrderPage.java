package com.undercontroll.infrastructure.ai;

import com.fasterxml.jackson.annotation.JsonProperty;
import java.util.List;

public record OrderPage(
        List<OrderLine> orders,
        int page,
        long total,
        @JsonProperty("has_more") boolean hasMore
) {
}
