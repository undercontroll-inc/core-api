package com.undercontroll.infrastructure.persistence.entity;

import com.undercontroll.domain.model.insight.InsightAttemptStatus;
import java.time.Instant;
import lombok.Setter;
import lombok.experimental.Accessors;

@Setter
@Accessors(fluent = true, chain = true)
public final class InsightAttemptJpaEntityBuilder {
    private Long id;
    private Long jobId;
    private Integer attemptNumber;
    private InsightAttemptStatus status;
    private String draft;
    private String validationErrors;
    private String errorKind;
    private String errorMessage;
    private Integer llmCalls;
    private Instant startedAt;
    private Instant finishedAt;

    InsightAttemptJpaEntityBuilder() {}

    public InsightAttemptJpaEntity build() {
        return new InsightAttemptJpaEntity(
                id,
                jobId,
                attemptNumber,
                status,
                draft,
                validationErrors,
                errorKind,
                errorMessage,
                llmCalls,
                startedAt,
                finishedAt);
    }
}
