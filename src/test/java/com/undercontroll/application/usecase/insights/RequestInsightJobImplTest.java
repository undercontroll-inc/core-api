package com.undercontroll.application.usecase.insights;

import com.undercontroll.application.dto.insights.EnqueueInsightJobResult;
import com.undercontroll.application.dto.insights.EnqueueInsightJobStatus;
import com.undercontroll.application.exception.InsightsDisabledException;
import com.undercontroll.application.exception.MarketSnapshotAwaitingException;
import com.undercontroll.application.port.in.insights.EnqueueInsightJobUseCase;
import com.undercontroll.domain.model.insight.InsightJob;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

class RequestInsightJobImplTest {

    private final EnqueueInsightJobUseCase enqueue = mock(EnqueueInsightJobUseCase.class);
    private final RequestInsightJobService useCase = new RequestInsightJobService(enqueue);

    @Test
    @DisplayName("an admin request requeues failed jobs and returns the job")
    void returnsJob() {
        InsightJob job = mock(InsightJob.class);
        when(enqueue.execute(true)).thenReturn(new EnqueueInsightJobResult(EnqueueInsightJobStatus.ENQUEUED, job));

        assertSame(job, useCase.requestJob());
    }

    @Test
    @DisplayName("no published snapshot and a disabled provider are explicit errors")
    void errors() {
        when(enqueue.execute(true)).thenReturn(EnqueueInsightJobResult.awaitingData());
        assertThrows(MarketSnapshotAwaitingException.class, useCase::execute);

        when(enqueue.execute(true)).thenReturn(EnqueueInsightJobResult.disabled());
        assertThrows(InsightsDisabledException.class, useCase::execute);
    }
}
