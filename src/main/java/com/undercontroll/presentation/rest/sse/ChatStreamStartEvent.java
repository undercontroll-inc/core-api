package com.undercontroll.presentation.rest.sse;



public record ChatStreamStartEvent(String conversationId, Long userMessageId) {

    public ChatStreamStartEvent(String conversationId) {
        this(conversationId, null);
    }
}
