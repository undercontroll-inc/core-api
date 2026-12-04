package com.undercontroll.application.dto.stockimport;

public record MatchCandidateResult(
        Integer componentId,
        String name,
        String brand,
        Long currentQuantity,
        Double price,
        double score
) {
    public static MatchCandidateResult fromDomain(com.undercontroll.domain.model.stockimport.MatchCandidate source) {
        if (source == null) return null;
        return new MatchCandidateResult(
                source.componentId(),
                source.name(),
                source.brand(),
                source.currentQuantity(),
                source.price(),
                source.score());
    }
}
