package com.undercontroll.application.port.in.chat;

import com.undercontroll.domain.model.chat.Conversation;

public interface GetConversationUseCase {

    Conversation execute(String conversationId);
}
