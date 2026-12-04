package com.undercontroll.application.usecase.chat;

import com.undercontroll.application.port.in.chat.ChatStreamSink;
import java.util.ArrayList;
import java.util.List;

class StreamChatMessageImplTestRecordingSink implements ChatStreamSink {

    final List<String> recordedEvents = new ArrayList<>();
    Runnable cancel = () -> {
    };

    @Override
    public void start(String conversationId) {
        recordedEvents.add("start:" + conversationId);
    }

    @Override
    public void status(String phase) {
        recordedEvents.add("status:" + phase);
    }

    @Override
    public void delta(String chunk) {
        recordedEvents.add("delta:" + chunk);
    }

    @Override
    public void complete(String fullContent) {
        recordedEvents.add("done:" + fullContent);
    }

    @Override
    public void partial(String content, String reason) {
        recordedEvents.add("partial:" + reason + ":" + content);
    }

    @Override
    public void error(String code, String message) {
        recordedEvents.add("error:" + code);
    }

    @Override
    public void onCancel(Runnable action) {
        cancel = action;
    }
}
