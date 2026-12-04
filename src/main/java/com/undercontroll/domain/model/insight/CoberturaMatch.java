package com.undercontroll.domain.model.insight;

import com.undercontroll.domain.model.market.MatchCoverage;

public record CoberturaMatch(
        int nivel1Exato,
        int nivel2MarcaCategoria,
        int nivel3Categoria,
        int semMatch
) {
    public static CoberturaMatch from(MatchCoverage coverage) {
        if (coverage == null) {
            return new CoberturaMatch(0, 0, 0, 0);
        }
        return new CoberturaMatch(
                coverage.exact(),
                coverage.brandCategory(),
                coverage.category(),
                coverage.none()
        );
    }
}
