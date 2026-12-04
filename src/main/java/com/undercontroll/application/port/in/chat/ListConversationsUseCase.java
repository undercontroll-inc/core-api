package com.undercontroll.application.port.in.chat;

import com.undercontroll.application.dto.chat.ListConversationsCommand;
import com.undercontroll.application.dto.chat.ListConversationsResult;

public interface ListConversationsUseCase {

    ListConversationsResult execute(ListConversationsCommand input);

}
