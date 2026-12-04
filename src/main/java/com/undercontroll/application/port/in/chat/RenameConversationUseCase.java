package com.undercontroll.application.port.in.chat;

import com.undercontroll.application.dto.chat.RenameConversationCommand;
import com.undercontroll.application.dto.chat.ConversationResult;

public interface RenameConversationUseCase {

    ConversationResult execute(RenameConversationCommand input);

}
