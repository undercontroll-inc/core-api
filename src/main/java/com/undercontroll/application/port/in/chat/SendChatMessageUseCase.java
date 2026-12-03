package com.undercontroll.application.port.in.chat;

import com.undercontroll.application.dto.chat.SendChatMessageCommand;
import com.undercontroll.application.dto.chat.SendChatMessageResult;

public interface SendChatMessageUseCase {

    SendChatMessageResult execute(SendChatMessageCommand input);

}
