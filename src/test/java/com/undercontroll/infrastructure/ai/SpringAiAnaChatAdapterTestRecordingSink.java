package com.undercontroll.infrastructure.ai;

import com.undercontroll.application.port.in.chat.ChatStreamSink;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.TimeUnit;

class SpringAiAnaChatAdapterTestRecordingSink implements ChatStreamSink {

    final List<String> events = new ArrayList<>();
    private final CountDownLatch done = new CountDownLatch(1);

    @Override
    public void start(String conversationId) {
        events.add("start:" + conversationId);
    }

    @Override
    public void status(String phase) {
        events.add("status:" + phase);
    }

    @Override
    public void delta(String chunk) {
        events.add("delta:" + chunk);
    }

    @Override
    public void complete(String fullContent) {
        events.add("done:" + fullContent);
        done.countDown();
    }

    @Override
    public void partial(String content, String reason) {
        events.add("partial:" + reason + ":" + content);
        done.countDown();
    }

    @Override
    public void error(String code, String message) {
        events.add("error:" + code);
        done.countDown();
    }

    boolean await() throws InterruptedException {
        return done.await(3, TimeUnit.SECONDS);
    }
}
