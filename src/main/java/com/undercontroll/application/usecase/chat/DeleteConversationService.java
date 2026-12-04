package com.undercontroll.application.usecase.chat;

import com.undercontroll.application.exception.ConversationMemoryUnavailableException;
import com.undercontroll.application.port.out.ConversationMemoryGateway;
import com.undercontroll.domain.repository.ConversationRepository;
import com.undercontroll.application.port.out.ConversationListVersionGateway;
import com.undercontroll.application.port.out.CurrentUserIdGateway;
import com.undercontroll.domain.model.chat.ConversationKey;
import com.undercontroll.application.port.in.chat.DeleteConversationUseCase;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import java.time.Clock;

@Slf4j
@Service
@RequiredArgsConstructor
public class DeleteConversationService implements DeleteConversationUseCase {

    private final CurrentUserIdGateway currentUserIdPort;
    private final ConversationRepository conversations;
    private final ConversationListVersionGateway listVersion;
    private final ConversationMemoryGateway memory;
    private final Clock clock;

    @Override
    public void execute(String conversationId) {
        ConversationKey key = ConversationRequests.key(currentUserIdPort.require(), conversationId);
        if (!conversations.softDelete(key.userId(), key.conversationId(), clock.instant())) {
            return;
        }
        listVersion.bump(key.userId());
        try {
            memory.clear(key);
        } catch (ConversationMemoryUnavailableException ex) {
            log.warn("Ana memory clear failed conversationId={}", key.conversationId());
        }
        log.info("Conversation deleted userId={} conversationId={}", key.userId(), key.conversationId());
    }
}
