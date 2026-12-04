package com.undercontroll.infrastructure.persistence.entity;

import com.undercontroll.domain.model.chat.AnaReplyState;
import com.undercontroll.domain.model.chat.ChatMessageRole;
import java.time.Instant;
import lombok.Setter;
import lombok.experimental.Accessors;

@Setter
@Accessors(fluent = true, chain = true)
public final class ChatMessageJpaEntityBuilder {
    private Long id;
    private Long conversationId;
    private int seq;
    private ChatMessageRole role;
    private String content;
    private AnaReplyState state;
    private String reason;
    private Instant createdAt;

    ChatMessageJpaEntityBuilder() {}

    public ChatMessageJpaEntity build() {
        return new ChatMessageJpaEntity(
                id,
                conversationId,
                seq,
                role,
                content,
                state,
                reason,
                createdAt);
    }
}
