package com.undercontroll.application.port.in.chat;

import com.undercontroll.application.dto.chat.RenameConversationCommand;
import com.undercontroll.domain.model.chat.Conversation;

public interface RenameConversationUseCase {

    Conversation execute(RenameConversationCommand input);

}
