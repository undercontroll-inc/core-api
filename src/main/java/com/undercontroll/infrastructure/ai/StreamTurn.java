package com.undercontroll.infrastructure.ai;

import com.undercontroll.application.exception.AnaUnavailableException;
import com.undercontroll.application.port.in.chat.ChatStreamSink;
import com.undercontroll.domain.model.chat.AnaReply;
import com.undercontroll.domain.model.time.ElapsedTime;
import com.undercontroll.infrastructure.metrics.FeatureMetrics;
import java.util.concurrent.TimeoutException;
import java.util.concurrent.atomic.AtomicBoolean;
import org.springframework.ai.chat.model.ChatResponse;

@lombok.extern.slf4j.Slf4j
final class StreamTurn {

    private final String conversationId;
    private final long started;
    private final ChatStreamSink sink;
    private final FeatureMetrics metrics;
    private final TurnText text = new TurnText();
    private final AtomicBoolean finished = new AtomicBoolean();

    StreamTurn(String conversationId, long started, ChatStreamSink sink, FeatureMetrics metrics) {
        this.conversationId = conversationId;
        this.started = started;
        this.sink = sink;
        this.metrics = metrics;
    }

    void next(ChatResponse response) {
        String chunk = text.add(response);
        if (!chunk.isEmpty()) {
            sink.delta(chunk);
        }
    }

    void completed() {
        if (!finished.compareAndSet(false, true)) {
            return;
        }
        if (text.isBlank()) {
            log.warn("Ana chat stream unavailable conversationId={} durationMs={}",
                    conversationId, ElapsedTime.millisSince(started));
            metrics.record(SpringAiAnaChatAdapter.EMPTY, text.finishReason, started);
            sink.error(AnaUnavailableException.CODE, AnaUnavailableException.MESSAGE);
            return;
        }
        AnaReply reply = text.reply();
        metrics.record(reply.state().name(), text.finishReason, started);
        log.info("Ana chat stream finished conversationId={} state={} reason={} durationMs={}",
                conversationId, reply.state(), reply.reason(), ElapsedTime.millisSince(started));
        if (reply.isCompleted()) {
            sink.complete(reply.content());
        } else {
            sink.partial(reply.content(), reply.reason());
        }
    }

    void failed(Throwable error) {
        if (!finished.compareAndSet(false, true)) {
            return;
        }
        log.warn("Ana chat stream failed conversationId={} partial={} durationMs={} cause={}",
                conversationId, !text.isBlank(), ElapsedTime.millisSince(started), error.toString());
        boolean timeout = error instanceof TimeoutException;
        metrics.record(text.isBlank() ? LlmErrorClassifier.classify(error).kind().name() : SpringAiAnaChatAdapter.PARTIAL,
                AnaFinishReason.of(error), started);
        if (!text.isBlank()) {
            sink.partial(text.content(), AnaFinishReason.of(error));
        } else if (timeout) {
            sink.error(AnaUnavailableException.TIMEOUT_CODE, AnaUnavailableException.TIMEOUT_MESSAGE);
        } else {
            sink.error(AnaUnavailableException.CODE, AnaUnavailableException.MESSAGE);
        }
    }

    void cancelled() {
        if (finished.compareAndSet(false, true)) {
            log.info("Ana chat stream cancelled conversationId={} durationMs={}",
                    conversationId, ElapsedTime.millisSince(started));
            metrics.record(SpringAiAnaChatAdapter.CANCELLED, null, started);
        }
    }
}
