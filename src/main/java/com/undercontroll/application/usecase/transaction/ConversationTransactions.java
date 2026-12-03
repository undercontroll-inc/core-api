package com.undercontroll.application.usecase.transaction;

import com.undercontroll.domain.model.chat.AnaReplyState;
import com.undercontroll.domain.model.chat.AppendedMessage;
import com.undercontroll.domain.model.chat.Conversation;
import com.undercontroll.domain.model.chat.ConversationKey;
import com.undercontroll.domain.model.chat.ConversationPosition;
import com.undercontroll.domain.model.chat.StoredChatMessage;
import com.undercontroll.domain.repository.ConversationRepository;
import java.time.Instant;
import com.undercontroll.domain.repository.ConversationHistoryRepository;
import com.undercontroll.application.exception.ConversationCreationConflictException;
import java.util.List;
import java.util.Optional;
import org.springframework.transaction.annotation.Transactional;

public class ConversationTransactions implements ConversationRepository {

    private final ConversationHistoryRepository operations;
    private final ConversationAppendTransactions appends;

    public ConversationTransactions(ConversationHistoryRepository operations, ConversationAppendTransactions appends) {
        this.operations = operations;
        this.appends = appends;
    }

    @Override
    @Transactional(readOnly = true)
    public Optional<Conversation> findActive(Integer userId, String publicId) {
        return operations.findActive(userId, publicId);
    }

    @Override
    public AppendedMessage appendUserMessage(ConversationKey key, String content, Instant now) {
        var existing = appends.appendToExisting(key, content, now);
        if (existing.isPresent()) {
            return existing.get();
        }
        try {
            appends.createEmpty(key, content, now);
        } catch (ConversationCreationConflictException concurrentCreator) {
            // The failed insertion has rolled back. Retry the lookup in its own transaction.
        }
        return appends.appendToExisting(key, content, now).orElseThrow(() ->
                new IllegalStateException("Conversation " + key.conversationId() + " could not be created"));
    }

    @Override
    @Transactional
    public AppendedMessage appendAssistantMessage(
            Long conversationId,
            String content,
            AnaReplyState state,
            String reason,
            Instant now
    ) {
        return operations.appendAssistantMessage(conversationId, content, state, reason, now);
    }

    @Override
    @Transactional(readOnly = true)
    public List<Conversation> list(Integer userId, ConversationPosition after, int limit) {
        return operations.list(userId, after, limit);
    }

    @Override
    @Transactional(readOnly = true)
    public List<StoredChatMessage> messagesBefore(Long conversationId, Integer beforeSeq, int limit) {
        return operations.messagesBefore(conversationId, beforeSeq, limit);
    }

    @Override
    @Transactional
    public Optional<Conversation> rename(Integer userId, String publicId, String title, Instant now) {
        return operations.rename(userId, publicId, title, now);
    }

    @Override
    @Transactional
    public boolean softDelete(Integer userId, String publicId, Instant now) {
        return operations.softDelete(userId, publicId, now);
    }

    @Override
    @Transactional
    public int purgeDeleted(Instant deletedBefore) {
        return operations.purgeDeleted(deletedBefore);
    }
}
