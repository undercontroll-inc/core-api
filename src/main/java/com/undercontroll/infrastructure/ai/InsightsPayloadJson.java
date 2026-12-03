package com.undercontroll.infrastructure.ai;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonProperty;
import java.util.List;

@JsonIgnoreProperties(ignoreUnknown = true)
public record InsightsPayloadJson(
        @JsonProperty("periodo") InsightPeriodoJson periodo,
        @JsonProperty("cobertura_match") InsightCoberturaMatchJson coberturaMatch,
        @JsonProperty("insights") List<InsightInsightItemJson> insights,
        @JsonProperty("produtos_em_alta") List<InsightProdutoEmAltaJson> produtosEmAlta,
        @JsonProperty("limitacoes") List<String> limitacoes
) {

}
