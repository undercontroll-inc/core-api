package com.undercontroll.application.dto.chat;

import com.undercontroll.domain.model.chat.AnaReply;

public record SendChatMessageResult(String conversationId, AnaReply reply, Long userMessageId, Long assistantMessageId) {

    public SendChatMessageResult(String conversationId, AnaReply reply) {
        this(conversationId, reply, null, null);
    }
}
