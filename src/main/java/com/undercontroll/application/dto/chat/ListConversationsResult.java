package com.undercontroll.application.dto.chat;

import com.undercontroll.domain.model.chat.ConversationPage;
import java.util.List;

public record ListConversationsResult(List<ConversationResult> items, String nextCursor) {
    public static ListConversationsResult from(ConversationPage page) {
        return new ListConversationsResult(page.items().stream().map(ConversationResult::from).toList(), page.nextCursor());
    }
}
