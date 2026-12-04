package com.undercontroll.application.dto.chat;

import com.undercontroll.domain.model.chat.AnaReply;

public record SendChatMessageResult(String conversationId, AnaReply reply, Long userMessageId, Long assistantMessageId) {

    public String content() {
        return reply.content();
    }

    public String state() {
        return reply.state().name().toLowerCase(java.util.Locale.ROOT);
    }

    public String reason() {
        return reply.reason();
    }

    public SendChatMessageResult(String conversationId, AnaReply reply) {
        this(conversationId, reply, null, null);
    }
}
