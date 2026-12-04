package com.undercontroll.infrastructure.ai;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonProperty;

@JsonIgnoreProperties(ignoreUnknown = true)
public record InsightInsightItemJson(
        @JsonProperty("candidate_id") String candidateId,
        @JsonProperty("texto") String texto,
        @JsonProperty("tipo") String tipo,
        @JsonProperty("categoria") String categoria,
        @JsonProperty("categoria_nome") String categoriaNome,
        @JsonProperty("evidencia") InsightEvidenciaJson evidencia,
        @JsonProperty("confianca") String confianca,
        @JsonProperty("relacao_com_consertos") String relacaoComConsertos,
        @JsonProperty("acao_sugerida") String acaoSugerida
) {
}
