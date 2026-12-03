package com.undercontroll.application.port.in.chat;

import com.undercontroll.application.dto.chat.ListConversationsCommand;
import com.undercontroll.domain.model.chat.ConversationPage;

public interface ListConversationsUseCase {

    ConversationPage execute(ListConversationsCommand input);

}
