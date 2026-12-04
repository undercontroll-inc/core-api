package com.undercontroll.infrastructure.persistence.entity;

import com.undercontroll.domain.model.chat.TitleSource;
import java.time.Instant;
import lombok.Setter;
import lombok.experimental.Accessors;

@Setter
@Accessors(fluent = true, chain = true)
public final class ChatConversationJpaEntityBuilder {
    private Long id;
    private Integer userId;
    private String publicId;
    private String title;
    private TitleSource titleSource;
    private String lastMessagePreview;
    private int messageCount;
    private int lastSeq;
    private Instant createdAt;
    private Instant updatedAt;
    private Instant lastMessageAt;
    private Instant deletedAt;

    ChatConversationJpaEntityBuilder() {}

    public ChatConversationJpaEntity build() {
        return new ChatConversationJpaEntity(
                id,
                userId,
                publicId,
                title,
                titleSource,
                lastMessagePreview,
                messageCount,
                lastSeq,
                createdAt,
                updatedAt,
                lastMessageAt,
                deletedAt);
    }
}
