package com.undercontroll.application.dto.chat;

import com.undercontroll.domain.model.chat.Conversation;
import java.time.Instant;

public record ConversationResult(String publicId, String title, String preview, int messageCount,
        Instant lastMessageAt, Instant createdAt) {
    public static ConversationResult from(Conversation value) {
        return new ConversationResult(value.publicId(), value.title(), value.preview(), value.messageCount(),
                value.lastMessageAt(), value.createdAt());
    }
}
