package com.undercontroll.infrastructure.ai;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonProperty;
import com.undercontroll.domain.model.insight.InsightDraft;
import com.undercontroll.domain.model.insight.InsightDraftItem;
import java.util.List;

@JsonIgnoreProperties(ignoreUnknown = true)
public record InsightDraftJson(@JsonProperty("insights") List<InsightDraftJsonItem> insights) {

    public static InsightDraftJson from(InsightDraft draft) {
        return new InsightDraftJson(draft.insights().stream()
                .map(item -> new InsightDraftJsonItem(item.candidateId(), item.text(), item.action()))
                .toList());
    }

    public InsightDraft toDomain() {
        return new InsightDraft(insights == null ? List.of() : insights.stream()
                .map(item -> item == null ? null : new InsightDraftItem(item.candidateId(), item.text(), item.action()))
                .toList());
    }
}
