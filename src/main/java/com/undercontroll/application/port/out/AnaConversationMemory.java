package com.undercontroll.application.port.out;

import com.undercontroll.domain.model.chat.ChatMessage;
import com.undercontroll.domain.model.chat.ConversationKey;
import java.time.Duration;
import java.util.List;
import java.util.Optional;

public interface AnaConversationMemory {

    List<ChatMessage> load(ConversationKey key);

    void append(ConversationKey key, ChatMessage user, ChatMessage assistant);

    void seed(ConversationKey key, List<ChatMessage> messages);

    void clear(ConversationKey key);

    Optional<ConversationLock> tryLock(ConversationKey key, Duration ttl);

    interface ConversationLock {

        void release();
    }
}
