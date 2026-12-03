package com.undercontroll.application.port.in.chat;

import com.undercontroll.domain.model.chat.Conversation;

public interface RenameConversationUseCase {

    Conversation execute(Input input);

    record Input(String conversationId, String title) {
    }
}
