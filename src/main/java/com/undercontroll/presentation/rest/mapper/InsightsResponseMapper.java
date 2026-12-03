package com.undercontroll.presentation.rest.mapper;

import com.undercontroll.domain.model.insight.CoberturaMatch;
import com.undercontroll.domain.model.insight.InsightItem;
import com.undercontroll.domain.model.insight.InsightMonthLabel;
import com.undercontroll.domain.model.insight.InsightType;
import com.undercontroll.domain.model.insight.InsightsPayload;
import com.undercontroll.domain.model.insight.ProdutoEmAlta;
import java.time.Instant;
import java.util.List;
import java.util.Map;
import com.undercontroll.presentation.rest.response.insights.MarketInsightsResponse;
import com.undercontroll.presentation.rest.response.insights.EvidenceResponse;
import com.undercontroll.presentation.rest.response.insights.MatchCoverageResponse;
import com.undercontroll.presentation.rest.response.insights.InsightItemResponse;
import com.undercontroll.presentation.rest.response.insights.RisingProductResponse;
import com.undercontroll.application.dto.insights.GetMarketInsightsResult;

public final class InsightsResponseMapper {

    private InsightsResponseMapper() {
    }

    public static MarketInsightsResponse from(GetMarketInsightsResult output) {
        InsightsPayload payload = output.payload();
        CoberturaMatch cobertura = payload == null ? null : payload.coberturaMatch();
        MatchCoverageResponse match = cobertura == null
                ? MatchCoverageResponse.empty()
                : new MatchCoverageResponse(
                cobertura.nivel1Exato(),
                cobertura.nivel2MarcaCategoria(),
                cobertura.nivel3Categoria(),
                cobertura.semMatch()
        );
        return new MarketInsightsResponse(
                output.state().name(),
                output.requestedBucketKey(),
                month(output.requestedBucketKey()),
                instant(output.snapshotPublishedAt()),
                output.availableBucketKey(),
                month(output.availableBucketKey()),
                payload == null || payload.periodo() == null ? null : payload.periodo().bucketComparacao(),
                instant(output.generatedAt()),
                output.failureReason(),
                match,
                payload == null || payload.insights() == null
                        ? List.of()
                        : payload.insights().stream().map(InsightsResponseMapper::mapInsight).toList(),
                payload == null || payload.produtosEmAlta() == null
                        ? List.of()
                        : payload.produtosEmAlta().stream().map(InsightsResponseMapper::mapRising).toList(),
                payload == null || payload.limitacoes() == null ? List.of() : payload.limitacoes()
        );
    }

    private static String month(String bucketKey) {
        return bucketKey == null ? null : InsightMonthLabel.of(bucketKey);
    }

    private static String instant(Instant instant) {
        return instant == null ? null : instant.toString();
    }

    private static InsightItemResponse mapInsight(InsightItem item) {
        Map<String, Object> fields = item.evidencia() == null || item.evidencia().campos() == null
                ? Map.of()
                : item.evidencia().campos();
        String view = item.evidencia() == null ? null : item.evidencia().view();
        return new InsightItemResponse(
                item.candidateId(),
                InsightType.normalize(item.tipo()),
                item.texto(),
                item.categoria(),
                item.categoriaNome(),
                new EvidenceResponse(view, fields),
                item.confianca(),
                item.relacaoComConsertos(),
                item.acaoSugerida()
        );
    }

    private static RisingProductResponse mapRising(ProdutoEmAlta product) {
        return new RisingProductResponse(
                product.nome(),
                product.marca(),
                product.modelo(),
                product.categoria(),
                product.rank(),
                product.variacaoPosicao(),
                product.score(),
                product.precoMediano(),
                product.precosValidos(),
                product.confianca(),
                product.atendidoPeloCliente()
        );
    }
}
