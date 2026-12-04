package com.undercontroll.application.port.out;

import com.undercontroll.domain.model.insight.InsightDraft;

public interface InsightDraftCodecGateway {

    String encode(InsightDraft draft);

    InsightDraft decode(String json);
}
