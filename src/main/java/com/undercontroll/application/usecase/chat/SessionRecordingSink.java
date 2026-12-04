package com.undercontroll.application.usecase.chat;

import com.undercontroll.application.dto.chat.AnaChatSession;
import com.undercontroll.application.port.in.chat.ChatStreamSink;
import com.undercontroll.domain.model.chat.AnaReply;
import java.util.Locale;
import java.util.concurrent.atomic.AtomicBoolean;

final class SessionRecordingSink implements ChatStreamSink {

    static final String CANCELED = "canceled";

    private final AnaTurnPreparer preparer;
    private final AnaChatSession session;
    private final ChatStreamSink delegate;
    private final AtomicBoolean settled = new AtomicBoolean();
    private final StringBuilder streamed = new StringBuilder();

    SessionRecordingSink(AnaChatSession session, ChatStreamSink delegate, AnaTurnPreparer preparer) {
        this.preparer = preparer;
        this.session = session;
        this.delegate = delegate;
    }

    @Override
    public void start(String conversationId) {
        delegate.start(conversationId, session.userMessageId());
    }

    @Override
    public void status(String phase) {
        delegate.status(phase);
    }

    @Override
    public void delta(String chunk) {
        synchronized (streamed) {
            streamed.append(chunk);
        }
        delegate.delta(chunk);
    }

    @Override
    public void complete(String fullContent) {
        Long messageId = settle(AnaReply.completed(fullContent));
        delegate.complete(fullContent, messageId);
    }

    @Override
    public void partial(String content, String reason) {
        Long messageId = settle(AnaReply.partial(content, reason));
        delegate.partial(content, reason, messageId);
    }

    @Override
    public void error(String code, String message) {
        settleStreamed(code == null ? null : code.toLowerCase(Locale.ROOT));
        delegate.error(code, message);
    }

    @Override
    public void onCancel(Runnable cancel) {
        delegate.onCancel(() -> {
            settleStreamed(CANCELED);
            cancel.run();
        });
    }

    private Long settle(AnaReply reply) {
        if (settled.compareAndSet(false, true)) {
            return preparer.finish(session, reply);
        }
        return null;
    }

    private void settleStreamed(String reason) {
        String content;
        synchronized (streamed) {
            content = streamed.toString();
        }
        if (content.isBlank()) {
            if (settled.compareAndSet(false, true)) {
                preparer.abandon(session);
            }
            return;
        }
        settle(AnaReply.partial(content, reason));
    }
}
