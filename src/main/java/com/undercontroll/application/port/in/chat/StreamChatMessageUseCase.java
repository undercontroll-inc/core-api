package com.undercontroll.application.port.in.chat;

import com.undercontroll.application.dto.chat.AnaChatSession;

public interface StreamChatMessageUseCase {

    AnaChatSession prepare(String message, String conversationId);

    void stream(AnaChatSession session, ChatStreamSink sink);
}
