package com.undercontroll.application.dto.chat;

public record SendChatMessageCommand(String message, String conversationId) {
}
