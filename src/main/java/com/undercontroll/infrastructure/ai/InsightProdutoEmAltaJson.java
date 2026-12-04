package com.undercontroll.infrastructure.ai;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonProperty;

@JsonIgnoreProperties(ignoreUnknown = true)
public record InsightProdutoEmAltaJson(
        @JsonProperty("nome") String nome,
        @JsonProperty("marca") String marca,
        @JsonProperty("modelo") String modelo,
        @JsonProperty("categoria") String categoria,
        @JsonProperty("rank") Integer rank,
        @JsonProperty("variacao_posicao") Integer variacaoPosicao,
        @JsonProperty("score") Double score,
        @JsonProperty("preco_mediano") Double precoMediano,
        @JsonProperty("precos_validos") Integer precosValidos,
        @JsonProperty("confianca") String confianca,
        @JsonProperty("atendido_pelo_cliente") Boolean atendidoPeloCliente
) {
}
