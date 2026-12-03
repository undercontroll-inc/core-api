package com.undercontroll.domain.model.chat;

import java.time.Instant;

public record ConversationPosition(Instant lastMessageAt, long id) {
}
