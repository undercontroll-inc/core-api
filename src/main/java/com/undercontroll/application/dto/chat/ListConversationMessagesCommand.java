package com.undercontroll.application.dto.chat;

public record ListConversationMessagesCommand(String conversationId, String cursor, Integer limit) {
}
