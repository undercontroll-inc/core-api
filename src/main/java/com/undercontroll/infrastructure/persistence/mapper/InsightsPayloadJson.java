package com.undercontroll.infrastructure.persistence.mapper;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonProperty;
import java.util.List;
import com.undercontroll.infrastructure.ai.InsightInsightItemJson;
import com.undercontroll.infrastructure.ai.InsightCoberturaMatchJson;
import com.undercontroll.infrastructure.ai.InsightProdutoEmAltaJson;
import com.undercontroll.infrastructure.ai.InsightPeriodoJson;

@JsonIgnoreProperties(ignoreUnknown = true)
public record InsightsPayloadJson(
        @JsonProperty("periodo") InsightPeriodoJson periodo,
        @JsonProperty("cobertura_match") InsightCoberturaMatchJson coberturaMatch,
        @JsonProperty("insights") List<InsightInsightItemJson> insights,
        @JsonProperty("produtos_em_alta") List<InsightProdutoEmAltaJson> produtosEmAlta,
        @JsonProperty("limitacoes") List<String> limitacoes
) {

}
