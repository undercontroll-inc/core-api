package com.undercontroll.application.dto.chat;

import com.undercontroll.domain.model.chat.MessagePage;
import java.util.List;

public record ChatMessagePageResult(List<ChatMessageResult> items, String nextCursor) {
    public static ChatMessagePageResult from(MessagePage page) {
        return new ChatMessagePageResult(page.items().stream().map(ChatMessageResult::from).toList(), page.nextCursor());
    }
}
