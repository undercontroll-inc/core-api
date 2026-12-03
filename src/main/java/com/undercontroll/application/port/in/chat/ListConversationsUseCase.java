package com.undercontroll.application.port.in.chat;

import com.undercontroll.domain.model.chat.ConversationPage;

public interface ListConversationsUseCase {

    ConversationPage execute(Input input);

    record Input(String cursor, Integer limit) {
    }
}
