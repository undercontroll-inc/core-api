package com.undercontroll.application.port.in.chat;

import com.undercontroll.domain.model.chat.AnaReply;

public interface SendChatMessageUseCase {

    Output execute(Input input);

    record Input(String message, String conversationId) {
    }

    record Output(String conversationId, AnaReply reply, Long userMessageId, Long assistantMessageId) {

        public Output(String conversationId, AnaReply reply) {
            this(conversationId, reply, null, null);
        }
    }
}
