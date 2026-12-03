package com.undercontroll.application.port.in.chat;

import com.undercontroll.domain.model.chat.Conversation;
import com.undercontroll.domain.model.chat.MessagePage;

public interface ListConversationMessagesUseCase {

    Output execute(Input input);

    record Input(String conversationId, String cursor, Integer limit) {
    }

    record Output(Conversation conversation, MessagePage page, String version) {
    }
}
