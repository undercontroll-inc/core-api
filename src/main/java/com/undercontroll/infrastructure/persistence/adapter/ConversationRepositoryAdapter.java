package com.undercontroll.infrastructure.persistence.adapter;

import com.undercontroll.domain.exception.ConversationNotFoundException;
import com.undercontroll.domain.model.chat.AnaReplyState;
import com.undercontroll.domain.model.chat.AppendedMessage;
import com.undercontroll.domain.model.chat.ChatMessageRole;
import com.undercontroll.domain.model.chat.Conversation;
import com.undercontroll.domain.model.chat.ConversationKey;
import com.undercontroll.domain.model.chat.ConversationPosition;
import com.undercontroll.domain.service.chat.ConversationTitles;
import com.undercontroll.domain.model.chat.StoredChatMessage;
import com.undercontroll.domain.model.chat.TitleSource;
import com.undercontroll.domain.repository.ConversationHistoryRepository;
import com.undercontroll.domain.repository.ConversationAppendRepository;
import com.undercontroll.application.exception.ConversationCreationConflictException;
import com.undercontroll.infrastructure.persistence.mapper.ChatMapper;
import com.undercontroll.infrastructure.persistence.entity.ChatConversationJpaEntity;
import com.undercontroll.infrastructure.persistence.entity.ChatMessageJpaEntity;
import com.undercontroll.infrastructure.persistence.repository.ChatConversationJpaRepository;
import com.undercontroll.infrastructure.persistence.repository.ChatMessageJpaRepository;
import java.time.Instant;
import java.util.List;
import java.util.Optional;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.data.domain.PageRequest;
import org.springframework.stereotype.Repository;

@Repository
public class ConversationRepositoryAdapter implements ConversationHistoryRepository, ConversationAppendRepository {

    static final int PURGE_BATCH = 200;

    private final ChatConversationJpaRepository conversations;
    private final ChatMessageJpaRepository messages;
    private final ChatMapper mapper;

    public ConversationRepositoryAdapter(
            ChatConversationJpaRepository conversations,
            ChatMessageJpaRepository messages,
            ChatMapper mapper
    ) {
        this.conversations = conversations;
        this.messages = messages;
        this.mapper = mapper;
    }

    @Override
    public Optional<Conversation> findActive(Integer userId, String publicId) {
        return conversations.findByUserIdAndPublicIdAndDeletedAtIsNull(userId, publicId).map(mapper::toDomain);
    }

    @Override
    public AppendedMessage appendAssistantMessage(
            Long conversationId,
            String content,
            AnaReplyState state,
            String reason,
            Instant now
    ) {
        ChatConversationJpaEntity conversation = conversations.findByIdForUpdate(conversationId)
                .orElseThrow(() -> new ConversationNotFoundException(String.valueOf(conversationId)));
        return append(conversation, ChatMessageRole.ASSISTANT, content, state, reason, now);
    }

    @Override
    public List<Conversation> list(Integer userId, ConversationPosition after, int limit) {
        PageRequest page = PageRequest.of(0, limit);
        List<ChatConversationJpaEntity> found = after == null
                ? conversations.findRecent(userId, page)
                : conversations.findRecentAfter(userId, after.lastMessageAt(), after.id(), page);
        return found.stream().map(mapper::toDomain).toList();
    }

    @Override
    public List<StoredChatMessage> messagesBefore(Long conversationId, Integer beforeSeq, int limit) {
        PageRequest page = PageRequest.of(0, limit);
        List<ChatMessageJpaEntity> found = beforeSeq == null
                ? messages.findLatest(conversationId, page)
                : messages.findBefore(conversationId, beforeSeq, page);
        return found.stream().map(mapper::toDomain).toList();
    }

    @Override
    public Optional<Conversation> rename(Integer userId, String publicId, String title, Instant now) {
        return conversations.findForUpdate(userId, publicId)
                .filter(conversation -> conversation.getDeletedAt() == null)
                .map(conversation -> {
                    conversation.setTitle(title);
                    conversation.setTitleSource(TitleSource.USER);
                    conversation.setUpdatedAt(now);
                    return mapper.toDomain(conversations.saveAndFlush(conversation));
                });
    }

    @Override
    public boolean softDelete(Integer userId, String publicId, Instant now) {
        return conversations.softDelete(userId, publicId, now) > 0;
    }

    @Override
    public int purgeDeleted(Instant deletedBefore) {
        List<Long> ids = conversations.findDeletedBefore(deletedBefore, PageRequest.of(0, PURGE_BATCH));
        if (ids.isEmpty()) {
            return 0;
        }
        messages.deleteByConversationIds(ids);
        return conversations.deleteByIds(ids);
    }

    @Override
    public Optional<AppendedMessage> appendToExisting(ConversationKey key, String content, Instant now) {
        Optional<ChatConversationJpaEntity> locked = conversations.findForUpdate(key.userId(), key.conversationId());
        if (locked.isEmpty()) {
            return Optional.empty();
        }
        ChatConversationJpaEntity conversation = locked.get();
        if (conversation.getDeletedAt() != null) {
            throw new ConversationNotFoundException(key.conversationId());
        }
        if (conversation.getMessageCount() == 0 && conversation.getTitleSource() == TitleSource.AUTO) {
            conversation.setTitle(ConversationTitles.title(content));
        }
        return Optional.of(append(conversation, ChatMessageRole.USER, content, AnaReplyState.COMPLETED, null, now));
    }

    @Override
    public void createEmpty(ConversationKey key, String content, Instant now) {
        try {
            conversations.saveAndFlush(ChatConversationJpaEntity.builder()
                    .userId(key.userId())
                    .publicId(key.conversationId())
                    .title(ConversationTitles.title(content))
                    .titleSource(TitleSource.AUTO)
                    .messageCount(0)
                    .lastSeq(0)
                    .createdAt(now)
                    .updatedAt(now)
                    .lastMessageAt(now)
                    .build());
        } catch (DataIntegrityViolationException alreadyCreated) {
            throw new ConversationCreationConflictException(alreadyCreated);
        }
    }

    private AppendedMessage append(
            ChatConversationJpaEntity conversation,
            ChatMessageRole role,
            String content,
            AnaReplyState state,
            String reason,
            Instant now
    ) {
        int seq = conversation.getLastSeq() + 1;
        ChatMessageJpaEntity saved = messages.save(ChatMessageJpaEntity.builder()
                .conversationId(conversation.getId())
                .seq(seq)
                .role(role)
                .content(content)
                .state(state)
                .reason(reason == null ? null : reason.length() > 40 ? reason.substring(0, 40) : reason)
                .createdAt(now)
                .build());
        conversation.setLastSeq(seq);
        conversation.setMessageCount(conversation.getMessageCount() + 1);
        conversation.setLastMessagePreview(ConversationTitles.preview(content));
        conversation.setLastMessageAt(now);
        conversation.setUpdatedAt(now);
        ChatConversationJpaEntity updated = conversations.saveAndFlush(conversation);
        return new AppendedMessage(mapper.toDomain(updated), saved.getId(), seq);
    }
}
