package com.undercontroll.application.port.in.insights;

import com.undercontroll.application.dto.insights.RunInsightJobOutcome;
import com.undercontroll.domain.model.insight.InsightJob;

public interface RunInsightJobUseCase {

    RunInsightJobOutcome execute(InsightJob job, String owner);

}
