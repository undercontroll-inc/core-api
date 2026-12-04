package com.undercontroll.application.dto.chat;

import com.undercontroll.domain.model.chat.Conversation;
import com.undercontroll.domain.model.chat.MessagePage;

public record ListConversationMessagesResult(Conversation conversation, MessagePage page, String version) {
    public String publicId() {
        return conversation.publicId();
    }

    public ChatMessagePageResult messages() {
        return ChatMessagePageResult.from(page);
    }

}
