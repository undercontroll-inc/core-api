package com.undercontroll.application.dto.insights;

public record MatchCoverageView(
        int exact,
        int brandCategory,
        int category,
        int none
) {
    public static MatchCoverageView empty() {
        return new MatchCoverageView(0, 0, 0, 0);
    }
}
