package com.undercontroll.application.dto.chat;

import com.undercontroll.domain.model.chat.StoredChatMessage;
import java.time.Instant;
import java.util.Locale;

public record ChatMessageResult(Long id, String role, String content, String state, String reason, Instant createdAt) {
    public static ChatMessageResult from(StoredChatMessage message) {
        return new ChatMessageResult(message.id(), lower(message.role()), message.content(), lower(message.state()),
                message.reason(), message.createdAt());
    }

    private static String lower(Enum<?> value) {
        return value == null ? null : value.name().toLowerCase(Locale.ROOT);
    }
}
