package com.undercontroll.application.dto.chat;

public record ListConversationsCommand(String cursor, Integer limit) {
}
