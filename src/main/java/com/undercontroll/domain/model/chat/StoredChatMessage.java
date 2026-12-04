package com.undercontroll.domain.model.chat;

import java.time.Instant;

public record StoredChatMessage(
        Long id,
        int seq,
        ChatMessageRole role,
        String content,
        AnaReplyState state,
        String reason,
        Instant createdAt
) {

    public boolean completed() {
        return state == AnaReplyState.COMPLETED;
    }
}
