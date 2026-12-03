package com.undercontroll.presentation.rest.response.insights;



public record MatchCoverageResponse(
        int exact,
        int brandCategory,
        int category,
        int none
) {
    public static MatchCoverageResponse empty() {
        return new MatchCoverageResponse(0, 0, 0, 0);
    }
}
