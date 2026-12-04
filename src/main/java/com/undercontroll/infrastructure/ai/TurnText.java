package com.undercontroll.infrastructure.ai;

import com.undercontroll.domain.model.chat.AnaReply;
import org.springframework.ai.chat.model.ChatResponse;

final class TurnText {

    private final StringBuilder content = new StringBuilder();
    volatile String finishReason;

    String add(ChatResponse response) {
        String reason = AnaFinishReason.of(response);
        if (reason != null) {
            finishReason = reason;
        }
        String chunk = SpringAiAnaChatAdapter.text(response);
        content.append(chunk);
        return chunk;
    }

    boolean isBlank() {
        return content.toString().isBlank();
    }

    String content() {
        return content.toString();
    }

    AnaReply reply() {
        String partialReason = AnaFinishReason.partialReason(finishReason);
        return partialReason == null
                ? AnaReply.completed(content())
                : AnaReply.partial(content(), partialReason);
    }
}
