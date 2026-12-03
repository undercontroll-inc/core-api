package com.undercontroll.application.port.out;

import com.undercontroll.domain.model.insight.InsightDraft;
import com.undercontroll.domain.model.insight.InsightDraftRequest;

public interface InsightsLlmGateway {

    InsightDraft draft(InsightDraftRequest request);
}
