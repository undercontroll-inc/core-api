package com.undercontroll.application.usecase.chat;

import com.undercontroll.domain.exception.ConversationNotFoundException;
import com.undercontroll.domain.repository.ConversationRepository;
import com.undercontroll.application.port.out.CurrentUserIdGateway;
import com.undercontroll.domain.model.chat.Conversation;
import com.undercontroll.application.dto.chat.ConversationResult;
import com.undercontroll.application.port.in.chat.GetConversationUseCase;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class GetConversationService implements GetConversationUseCase {

    private final CurrentUserIdGateway currentUserIdPort;
    private final ConversationRepository conversations;

    @Override
    public ConversationResult execute(String conversationId) {
        return ConversationResult.from(getConversation(conversationId));
    }

    Conversation getConversation(String conversationId) {
        String id = ConversationRequests.id(conversationId);
        return conversations.findActive(currentUserIdPort.require(), id)
                .orElseThrow(() -> new ConversationNotFoundException(id));
    }
}
