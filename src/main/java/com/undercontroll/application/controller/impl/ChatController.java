package com.undercontroll.application.controller.impl;

import com.undercontroll.application.controller.ChatApi;
import com.undercontroll.application.controller.sse.AnaChatSseSupport;
import com.undercontroll.application.dto.chat.ChatSuggestionsResponse;
import com.undercontroll.application.dto.chat.SendChatMessageCommand;
import com.undercontroll.application.dto.chat.SendChatMessageRequest;
import com.undercontroll.application.dto.chat.SendChatMessageResponse;
import com.undercontroll.application.dto.chat.SendChatMessageResult;
import com.undercontroll.application.port.in.chat.GetChatSuggestionsUseCase;
import com.undercontroll.application.port.in.chat.SendChatMessageUseCase;
import com.undercontroll.domain.model.chat.AnaReply;
import java.util.Locale;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.servlet.mvc.method.annotation.SseEmitter;

@RestController
@RequiredArgsConstructor
public class ChatController implements ChatApi {

    private final SendChatMessageUseCase sendChatMessagePort;
    private final GetChatSuggestionsUseCase getChatSuggestionsPort;
    private final AnaChatSseSupport anaChatSseSupport;

    @Override
    public ResponseEntity<SendChatMessageResponse> sendMessage(SendChatMessageRequest message) {
        SendChatMessageResult output = sendChatMessagePort.execute(
                new SendChatMessageCommand(message.content(), message.conversationId()));
        AnaReply reply = output.reply();
        return ResponseEntity.ok(new SendChatMessageResponse(
                output.conversationId(),
                reply.content(),
                reply.state().name().toLowerCase(Locale.ROOT),
                reply.reason(),
                output.userMessageId(),
                output.assistantMessageId()
        ));
    }

    @Override
    public ResponseEntity<SseEmitter> streamMessage(SendChatMessageRequest message) {
        return anaChatSseSupport.open(message);
    }

    @Override
    public ResponseEntity<ChatSuggestionsResponse> getSuggestions() {
        return ResponseEntity.ok(new ChatSuggestionsResponse(getChatSuggestionsPort.execute(false)));
    }

    @Override
    public ResponseEntity<ChatSuggestionsResponse> refreshSuggestions() {
        return ResponseEntity.ok(new ChatSuggestionsResponse(getChatSuggestionsPort.execute(true)));
    }
}
