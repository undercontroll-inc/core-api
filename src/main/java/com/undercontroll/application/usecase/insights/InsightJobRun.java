package com.undercontroll.application.usecase.insights;

import com.undercontroll.application.dto.insights.RunInsightJobOutcome;
import com.undercontroll.application.exception.InsightLeaseLostException;
import com.undercontroll.application.exception.InsightLlmException;
import com.undercontroll.application.exception.MarketDataUnavailableException;
import com.undercontroll.application.port.out.InsightsLlmGateway;
import com.undercontroll.domain.model.insight.InsightAttempt;
import com.undercontroll.domain.model.insight.InsightAttemptStatus;
import com.undercontroll.domain.model.insight.InsightDraft;
import com.undercontroll.application.dto.insights.InsightDraftRequest;
import com.undercontroll.domain.service.insight.InsightDraftValidator;
import com.undercontroll.domain.model.insight.InsightGenerationInput;
import com.undercontroll.domain.service.insight.InsightInputs;
import com.undercontroll.domain.model.insight.InsightJob;
import com.undercontroll.domain.service.insight.InsightNarrativeRenderer;
import com.undercontroll.domain.model.insight.LlmFailure;
import com.undercontroll.domain.model.insight.LlmFailureKind;
import com.undercontroll.domain.model.insight.MarketInsightPublication;
import com.undercontroll.domain.model.market.PublishedMarketSnapshot;
import com.undercontroll.domain.model.time.Deadline;
import java.time.Duration;
import java.time.Instant;
import java.util.List;
import java.util.Optional;

@lombok.extern.slf4j.Slf4j
final class InsightJobRun {

    private final InsightJobResources resources;

    private final InsightJob job;
    private final String owner;
    private InsightAttempt attempt;
    private int llmCalls;
    private RunInsightJobOutcome terminal;

    InsightJobRun(InsightJobResources resources, InsightJob job, String owner) {
        this.resources = resources;
        this.job = job;
        this.owner = owner;
    }

    RunInsightJobOutcome execute(Deadline deadline) {
        Optional<PublishedMarketSnapshot> snapshot = resources.marketSnapshotGateway().findPublished();
        if (snapshot.isEmpty() || snapshot.get().snapshotId() != job.snapshotId()) {
            return fail("SUPERSEDED", "Snapshot " + job.snapshotId() + " is no longer the published snapshot");
        }
        InsightsLlmGateway llm = resources.insightsLlmGateway().get();
        if (llm == null) {
            return fail(LlmFailureKind.CONFIG.name(), "Insights provider is disabled");
        }
        InsightGenerationInput input;
        try {
            input = InsightInputs.build(
                    resources.insightMarketDataLoader().load(job.bucketKey(), resources.generationSettings().repairCatalogDays()),
                    resources.marketViewGateway().findAllCurrentProducts(),
                    snapshot.get().partial()
            );
        } catch (MarketDataUnavailableException ex) {
            return retryLater("MARKET_DATA", ex.getMessage(), null);
        }
        try {
            InsightDraft draft = reusableDraft(input).orElseGet(() -> generate(llm, input, deadline));
            if (draft == null) {
                return terminal;
            }
            return publish(draft, input);
        } catch (InsightLlmException ex) {
            return llmFailure(ex);
        } catch (RuntimeException ex) {
            recordAttemptFailure("UNKNOWN", ex.toString());
            return retryLater("UNKNOWN", ex.toString(), null);
        }
    }

    private Optional<InsightDraft> reusableDraft(InsightGenerationInput input) {
        Optional<InsightDraft> stored = resources.insightJobGateway().findLatestAttempt(job.id())
                .filter(previous -> previous.status() == InsightAttemptStatus.VALID && previous.draft() != null)
                .map(previous -> resources.insightDraftCodec().decode(previous.draft()))
                .filter(draft -> InsightDraftValidator.validate(draft, input.candidates(), resources.contract()).isEmpty());
        stored.ifPresent(draft -> {
            attempt = resources.insightJobGateway().saveAttempt(new InsightAttempt(null, job.id(), job.attemptCount(),
                    InsightAttemptStatus.VALID, resources.insightDraftCodec().encode(draft), null, null, null, 0,
                    now(), null));
            log.info("Reusing validated insight draft jobId={} attempt={}", job.id(), job.attemptCount());
        });
        return stored;
    }

    private InsightDraft generate(InsightsLlmGateway llm, InsightGenerationInput input, Deadline deadline) {
        attempt = resources.insightJobGateway().saveAttempt(InsightAttempt.start(job.id(), job.attemptCount(), now()));
        if (input.candidates().isEmpty()) {
            InsightDraft empty = new InsightDraft(List.of());
            save(InsightAttemptStatus.VALID, empty, null);
            return empty;
        }
        InsightDraft draft;
        List<String> errors;
        try {
            draft = call(llm, InsightDraftRequest.first(input, resources.contract()), deadline);
            save(InsightAttemptStatus.DRAFTED, draft, null);
            errors = InsightDraftValidator.validate(draft, input.candidates(), resources.contract());
            resources.metrics().recordDraftValidation(false, errors.isEmpty());
        } catch (InsightLlmException ex) {
            if (ex.failure().kind() != LlmFailureKind.INVALID_OUTPUT) {
                throw ex;
            }
            draft = new InsightDraft(List.of());
            errors = List.of("The previous answer could not be used: " + ex.getMessage());
        }
        if (errors.isEmpty()) {
            save(InsightAttemptStatus.VALID, draft, null);
            return draft;
        }
        save(InsightAttemptStatus.INVALID, draft, errors);
        log.info("Repairing insight draft jobId={} errors={}", job.id(), errors.size());
        InsightDraft repaired;
        try {
            repaired = call(llm, InsightDraftRequest.repair(input, resources.contract(), draft, errors), deadline);
        } catch (InsightLlmException ex) {
            if (ex.failure().kind() == LlmFailureKind.INVALID_OUTPUT) {
                failInvalid(List.of(ex.getMessage()));
                return null;
            }
            throw ex;
        }
        List<String> remaining = InsightDraftValidator.validate(repaired, input.candidates(), resources.contract());
        resources.metrics().recordDraftValidation(true, remaining.isEmpty());
        if (!remaining.isEmpty()) {
            save(InsightAttemptStatus.INVALID, repaired, remaining);
            failInvalid(remaining);
            return null;
        }
        save(InsightAttemptStatus.VALID, repaired, null);
        return repaired;
    }

    private InsightDraft call(InsightsLlmGateway llm, InsightDraftRequest request, Deadline deadline) {
        int retries = 0;
        while (true) {
            if (deadline.expired()) {
                throw new InsightLlmException(LlmFailure.of(LlmFailureKind.TIMEOUT),
                        "Insight job deadline of " + resources.jobSettings().deadline() + " exhausted", null);
            }
            llmCalls++;
            try {
                return llm.draft(request);
            } catch (InsightLlmException ex) {
                LlmFailure failure = ex.failure();
                if (!failure.retryable() || retries >= resources.retryPolicy().maxRetries()) {
                    throw ex;
                }
                retries++;
                Duration delay = resources.retryPolicy().backoff(retries, failure, resources.random().nextDouble());
                if (delay.compareTo(deadline.remaining()) >= 0) {
                    throw ex;
                }
                log.warn("Insight draft call failed jobId={} kind={} status={} retry={} delayMs={}",
                        job.id(), failure.kind(), failure.httpStatus(), retries, delay.toMillis());
                pause(delay, ex);
            }
        }
    }

    private void pause(Duration delay, InsightLlmException cause) {
        try {
            resources.sleeper().sleep(delay);
        } catch (InterruptedException interrupted) {
            Thread.currentThread().interrupt();
            throw cause;
        }
    }

    private RunInsightJobOutcome publish(InsightDraft draft, InsightGenerationInput input) {
        MarketInsightPublication publication = new MarketInsightPublication(
                null,
                job.id(),
                attempt.id(),
                job.snapshotId(),
                input.bucketKey(),
                input.comparisonBucketKey(),
                InsightNarrativeRenderer.renderPayload(draft, input),
                resources.generationSettings().provider(),
                resources.generationSettings().model(),
                job.promptVersion(),
                now()
        );
        try {
            resources.insightJobGateway().publish(publication, owner, now());
            resources.metrics().insightsPublished(publication.publishedAt());
            return RunInsightJobOutcome.PUBLISHED;
        } catch (InsightLeaseLostException ex) {
            log.warn("Insight job lease lost before publishing jobId={}", job.id());
            return RunInsightJobOutcome.LEASE_LOST;
        } catch (RuntimeException ex) {
            log.warn("Insight publication failed jobId={} cause={}", job.id(), ex.toString());
            return retryLater("PUBLISH", ex.toString(), null);
        }
    }

    private RunInsightJobOutcome llmFailure(InsightLlmException ex) {
        LlmFailure failure = ex.failure();
        String kind = failure.kind().name();
        recordAttemptFailure(kind, ex.getMessage());
        if (failure.retryable()) {
            return retryLater(kind, ex.getMessage(), failure.retryAfter());
        }
        return fail(kind, ex.getMessage());
    }

    private void failInvalid(List<String> errors) {
        terminal = fail(LlmFailureKind.INVALID_OUTPUT.name(),
                "Draft still invalid after one repair: " + String.join("; ", errors));
    }

    private RunInsightJobOutcome retryLater(String kind, String message, Duration retryAfter) {
        if (job.attemptCount() >= resources.jobSettings().maxAttempts()) {
            return fail(kind, message + " (attempts exhausted)");
        }
        Duration wait = resources.jobSettings().rescheduleDelay().multipliedBy(1L << Math.min(job.attemptCount() - 1, 10));
        if (retryAfter != null && retryAfter.compareTo(wait) > 0) {
            wait = retryAfter;
        }
        Instant now = now();
        return resources.insightJobGateway().reschedule(job.id(), owner, now.plus(wait), error(kind, message), now)
                ? RunInsightJobOutcome.RESCHEDULED
                : RunInsightJobOutcome.LEASE_LOST;
    }

    private RunInsightJobOutcome fail(String kind, String message) {
        return resources.insightJobGateway().fail(job.id(), owner, error(kind, message), now())
                ? RunInsightJobOutcome.FAILED
                : RunInsightJobOutcome.LEASE_LOST;
    }

    private void recordAttemptFailure(String kind, String message) {
        if (attempt == null || attempt.status() == InsightAttemptStatus.VALID) {
            return;
        }
        attempt = resources.insightJobGateway().saveAttempt(new InsightAttempt(attempt.id(), job.id(), attempt.attemptNumber(),
                InsightAttemptStatus.FAILED, attempt.draft(), attempt.validationErrors(), kind,
                truncate(message), llmCalls, attempt.startedAt(), now()));
    }

    private void save(InsightAttemptStatus status, InsightDraft draft, List<String> errors) {
        boolean finished = status == InsightAttemptStatus.VALID;
        attempt = resources.insightJobGateway().saveAttempt(new InsightAttempt(attempt.id(), job.id(), attempt.attemptNumber(),
                status, resources.insightDraftCodec().encode(draft), errors == null ? null : truncate(String.join("\n", errors)),
                status == InsightAttemptStatus.INVALID ? LlmFailureKind.INVALID_OUTPUT.name() : null, null,
                llmCalls, attempt.startedAt(), finished ? now() : null));
    }
    private Instant now() {
        return resources.clock().instant();
    }

    private static String error(String kind, String message) {
        return truncate(kind + ": " + message);
    }

    private static String truncate(String message) {
        if (message == null) {
            return null;
        }
        return message.length() > RunInsightJobService.MAX_ERROR_LENGTH ? message.substring(0, RunInsightJobService.MAX_ERROR_LENGTH) : message;
    }
}
