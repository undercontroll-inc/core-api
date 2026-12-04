package com.undercontroll.application.port.in.chat;

import com.undercontroll.application.dto.chat.ConversationResult;

public interface GetConversationUseCase {

    ConversationResult execute(String conversationId);
}
