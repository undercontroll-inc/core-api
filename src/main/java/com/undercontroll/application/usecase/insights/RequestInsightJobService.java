package com.undercontroll.application.usecase.insights;

import com.undercontroll.application.exception.InsightsDisabledException;
import com.undercontroll.application.exception.MarketSnapshotAwaitingException;
import com.undercontroll.domain.model.insight.InsightJob;
import com.undercontroll.application.port.in.insights.EnqueueInsightJobUseCase;
import com.undercontroll.application.port.in.insights.RequestInsightJobUseCase;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class RequestInsightJobService implements RequestInsightJobUseCase {

    private final EnqueueInsightJobUseCase enqueueInsightJobPort;

    @Override
    public InsightJob execute() {
        EnqueueInsightJobUseCase.Result result = enqueueInsightJobPort.execute(true);
        return switch (result.status()) {
            case DISABLED -> throw new InsightsDisabledException();
            case AWAITING_DATA -> throw new MarketSnapshotAwaitingException();
            case ENQUEUED -> result.job();
        };
    }
}
