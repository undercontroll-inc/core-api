package com.undercontroll.application.port.in.insights;

import com.undercontroll.domain.model.insight.InsightJob;

public interface RunInsightJobUseCase {

    Outcome execute(InsightJob job, String owner);

    enum Outcome {
        PUBLISHED,
        RESCHEDULED,
        FAILED,
        LEASE_LOST
    }
}
