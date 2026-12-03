package com.undercontroll.domain.model.insight;

import java.util.List;

public record InsightsPayload(
        Periodo periodo,
        CoberturaMatch coberturaMatch,
        List<InsightItem> insights,
        List<ProdutoEmAlta> produtosEmAlta,
        List<String> limitacoes
) {

}
