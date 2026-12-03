package com.undercontroll.domain.model.insight;

public record InsightItem(
        String candidateId,
        String texto,
        String tipo,
        String categoria,
        String categoriaNome,
        Evidencia evidencia,
        String confianca,
        String relacaoComConsertos,
        String acaoSugerida
) {
}
