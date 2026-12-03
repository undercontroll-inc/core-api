package com.undercontroll.application.port.in.chat;

import com.undercontroll.application.dto.chat.ListConversationMessagesCommand;
import com.undercontroll.application.dto.chat.ListConversationMessagesResult;

public interface ListConversationMessagesUseCase {

    ListConversationMessagesResult execute(ListConversationMessagesCommand input);

}
