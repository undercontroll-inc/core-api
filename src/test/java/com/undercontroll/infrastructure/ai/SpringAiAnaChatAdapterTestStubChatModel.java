package com.undercontroll.infrastructure.ai;

import java.util.ArrayList;
import java.util.List;
import org.springframework.ai.chat.messages.AssistantMessage;
import org.springframework.ai.chat.metadata.ChatGenerationMetadata;
import org.springframework.ai.chat.model.ChatModel;
import org.springframework.ai.chat.model.ChatResponse;
import org.springframework.ai.chat.model.Generation;
import org.springframework.ai.chat.prompt.Prompt;
import reactor.core.publisher.Flux;

class SpringAiAnaChatAdapterTestStubChatModel implements ChatModel {

    private final List<String> chunks;
    private final String finishReason;
    private final RuntimeException error;

    SpringAiAnaChatAdapterTestStubChatModel(List<String> chunks, String finishReason, RuntimeException error) {
        this.chunks = chunks;
        this.finishReason = finishReason;
        this.error = error;
    }

    @Override
    public ChatResponse call(Prompt prompt) {
        if (error != null) {
            throw error;
        }
        return response(String.join("", chunks), finishReason);
    }

    @Override
    public Flux<ChatResponse> stream(Prompt prompt) {
        List<ChatResponse> responses = new ArrayList<>();
        for (int i = 0; i < chunks.size(); i++) {
            responses.add(response(chunks.get(i), i == chunks.size() - 1 ? finishReason : null));
        }
        Flux<ChatResponse> body = Flux.fromIterable(responses);
        if (error == null) {
            return body;
        }
        return body.concatWith(Flux.error(error));
    }

    private static ChatResponse response(String text, String finishReason) {
        ChatGenerationMetadata metadata = finishReason == null
                ? ChatGenerationMetadata.NULL
                : ChatGenerationMetadata.builder().finishReason(finishReason).build();
        return new ChatResponse(List.of(new Generation(new AssistantMessage(text), metadata)));
    }
}
