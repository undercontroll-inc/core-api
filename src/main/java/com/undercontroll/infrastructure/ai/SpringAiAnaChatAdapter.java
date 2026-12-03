package com.undercontroll.infrastructure.ai;

import com.undercontroll.application.exception.AnaUnavailableException;
import com.undercontroll.application.port.out.AnaChatGateway;
import com.undercontroll.application.port.in.chat.ChatStreamSink;
import com.undercontroll.domain.model.chat.AnaReply;
import com.undercontroll.domain.model.chat.AnaTurnRequest;
import com.undercontroll.domain.model.chat.ChatMessage;
import com.undercontroll.domain.support.Deadline;
import com.undercontroll.domain.support.Durations;
import com.undercontroll.infrastructure.metrics.FeatureMetrics;
import lombok.extern.slf4j.Slf4j;
import org.springframework.ai.chat.client.ChatClient;
import org.springframework.ai.chat.messages.AssistantMessage;
import org.springframework.ai.chat.messages.Message;
import org.springframework.ai.chat.messages.UserMessage;
import org.springframework.ai.chat.model.ChatResponse;
import reactor.core.Disposable;
import reactor.core.Disposables;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;
import reactor.core.scheduler.Schedulers;
import java.time.Duration;
import java.util.List;
import java.util.concurrent.TimeoutException;
import java.util.concurrent.atomic.AtomicBoolean;

@Slf4j
public class SpringAiAnaChatAdapter implements AnaChatGateway {

    static final String PARTIAL = "partial";
    static final String EMPTY = "empty";
    static final String CANCELLED = "cancelled";

    private final ChatClient anaChatClient;
    private final AnaWebSearchTool anaWebSearchTool;
    private final AnaShopTools anaShopTools;
    private final Duration firstTokenTimeout;
    private final Duration idleTimeout;
    private final FeatureMetrics metrics;

    public SpringAiAnaChatAdapter(
            ChatClient anaChatClient,
            AnaWebSearchTool anaWebSearchTool,
            AnaShopTools anaShopTools,
            Duration firstTokenTimeout,
            Duration idleTimeout,
            FeatureMetrics metrics
    ) {
        this.anaChatClient = anaChatClient;
        this.anaWebSearchTool = anaWebSearchTool;
        this.anaShopTools = anaShopTools;
        this.firstTokenTimeout = firstTokenTimeout;
        this.idleTimeout = idleTimeout;
        this.metrics = metrics;
    }

    @Override
    public AnaReply reply(AnaTurnRequest turn) {
        long started = System.nanoTime();
        log.info("Ana chat started conversationId={} tools={}", turn.conversationId(), toolsLabel(turn));
        TurnText text = new TurnText();
        try {
            responses(turn).doOnNext(text::add).blockLast();
        } catch (RuntimeException ex) {
            if (text.isBlank()) {
                log.warn("Ana chat failed conversationId={} durationMs={} cause={}",
                        turn.conversationId(), Durations.millisSince(started), ex.toString());
                metrics.record(LlmErrorClassifier.classify(ex).kind().name(), null, started);
                throw new AnaUnavailableException(ex);
            }
            log.warn("Ana chat interrupted conversationId={} durationMs={} cause={}",
                    turn.conversationId(), Durations.millisSince(started), ex.toString());
            metrics.record(PARTIAL, AnaFinishReason.of(ex), started);
            return AnaReply.partial(text.content(), AnaFinishReason.of(ex));
        }
        if (text.isBlank()) {
            log.warn("Ana chat unavailable conversationId={} durationMs={}",
                    turn.conversationId(), Durations.millisSince(started));
            metrics.record(EMPTY, text.finishReason, started);
            throw new AnaUnavailableException();
        }
        AnaReply reply = text.reply();
        metrics.record(reply.state().name(), text.finishReason, started);
        log.info("Ana chat finished conversationId={} state={} reason={} durationMs={}",
                turn.conversationId(), reply.state(), reply.reason(), Durations.millisSince(started));
        return reply;
    }

    @Override
    public void streamReply(AnaTurnRequest turn, ChatStreamSink sink) {
        long started = System.nanoTime();
        log.info("Ana chat stream started conversationId={} tools={}", turn.conversationId(), toolsLabel(turn));
        StreamTurn stream = new StreamTurn(turn.conversationId(), started, sink, metrics);
        Disposable.Swap subscription = Disposables.swap();
        sink.onCancel(() -> {
            stream.cancelled();
            subscription.dispose();
        });
        try {
            subscription.update(responses(turn)
                    .limitRate(1)
                    .subscribeOn(Schedulers.boundedElastic())
                    .subscribe(stream::next, stream::failed, stream::completed));
        } catch (RuntimeException ex) {
            stream.failed(ex);
        }
    }

    private Flux<ChatResponse> responses(AnaTurnRequest turn) {
        var spec = anaChatClient.prompt()
                .advisors(advisor -> advisor
                        .param(ShopBriefingAdvisor.PARAM, turn.briefing() == null ? "" : turn.briefing()))
                .messages(history(turn.history()))
                .user(turn.message());
        if (turn.webSearch()) {
            spec = spec.tools(anaShopTools, anaWebSearchTool);
        } else {
            spec = spec.tools(anaShopTools);
        }
        return withDeadline(spec.stream().chatResponse(), turn.deadline(), firstTokenTimeout, idleTimeout);
    }

    static <T> Flux<T> withDeadline(Flux<T> source, Deadline deadline, Duration firstToken, Duration idle) {
        return source.timeout(
                Mono.defer(() -> Mono.delay(deadline.cap(firstToken))),
                item -> Mono.defer(() -> Mono.delay(deadline.cap(idle)))
        );
    }

    static List<Message> history(List<ChatMessage> history) {
        return history.stream()
                .filter(message -> message.text() != null && !message.text().isBlank())
                .map(message -> message.role() == ChatMessage.Role.USER
                        ? (Message) new UserMessage(message.text())
                        : new AssistantMessage(message.text()))
                .toList();
    }

    private static String toolsLabel(AnaTurnRequest turn) {
        return turn.webSearch() ? "shop+web" : "shop";
    }

    private static String text(ChatResponse response) {
        if (response == null || response.getResult() == null || response.getResult().getOutput() == null) {
            return "";
        }
        String text = response.getResult().getOutput().getText();
        return text == null ? "" : text;
    }

    private static final class TurnText {

        private final StringBuilder content = new StringBuilder();
        private volatile String finishReason;

        String add(ChatResponse response) {
            String reason = AnaFinishReason.of(response);
            if (reason != null) {
                finishReason = reason;
            }
            String chunk = text(response);
            content.append(chunk);
            return chunk;
        }

        boolean isBlank() {
            return content.toString().isBlank();
        }

        String content() {
            return content.toString();
        }

        AnaReply reply() {
            String partialReason = AnaFinishReason.partialReason(finishReason);
            return partialReason == null
                    ? AnaReply.completed(content())
                    : AnaReply.partial(content(), partialReason);
        }
    }

    private static final class StreamTurn {

        private final String conversationId;
        private final long started;
        private final ChatStreamSink sink;
        private final FeatureMetrics metrics;
        private final TurnText text = new TurnText();
        private final AtomicBoolean finished = new AtomicBoolean();

        private StreamTurn(String conversationId, long started, ChatStreamSink sink, FeatureMetrics metrics) {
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
                        conversationId, Durations.millisSince(started));
                metrics.record(EMPTY, text.finishReason, started);
                sink.error(AnaUnavailableException.CODE, AnaUnavailableException.MESSAGE);
                return;
            }
            AnaReply reply = text.reply();
            metrics.record(reply.state().name(), text.finishReason, started);
            log.info("Ana chat stream finished conversationId={} state={} reason={} durationMs={}",
                    conversationId, reply.state(), reply.reason(), Durations.millisSince(started));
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
                    conversationId, !text.isBlank(), Durations.millisSince(started), error.toString());
            boolean timeout = error instanceof TimeoutException;
            metrics.record(text.isBlank() ? LlmErrorClassifier.classify(error).kind().name() : PARTIAL,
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
                        conversationId, Durations.millisSince(started));
                metrics.record(CANCELLED, null, started);
            }
        }
    }
}
