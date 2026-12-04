package com.undercontroll.domain.model.chat;

public record AnaReply(String content, AnaReplyState state, String reason) {

    public static AnaReply completed(String content) {
        return new AnaReply(content, AnaReplyState.COMPLETED, null);
    }

    public static AnaReply partial(String content, String reason) {
        return new AnaReply(content, AnaReplyState.PARTIAL, reason);
    }

    public boolean isCompleted() {
        return state == AnaReplyState.COMPLETED;
    }
}
