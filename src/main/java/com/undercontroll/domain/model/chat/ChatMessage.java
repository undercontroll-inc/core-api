package com.undercontroll.domain.model.chat;

public record ChatMessage(ChatMessageRole role, String text) {

    public static ChatMessage user(String text) {
        return new ChatMessage(ChatMessageRole.USER, text);
    }

    public static ChatMessage assistant(String text) {
        return new ChatMessage(ChatMessageRole.ASSISTANT, text);
    }
}
