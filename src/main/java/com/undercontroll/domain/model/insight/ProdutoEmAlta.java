package com.undercontroll.domain.model.insight;

public record ProdutoEmAlta(
        String nome,
        String marca,
        String modelo,
        String categoria,
        Integer rank,
        Integer variacaoPosicao,
        Double score,
        Double precoMediano,
        Integer precosValidos,
        String confianca,
        Boolean atendidoPeloCliente
) {
}
