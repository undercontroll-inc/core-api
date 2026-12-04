package com.undercontroll.domain.repository;

import com.undercontroll.domain.model.chat.AppendedMessage;
import com.undercontroll.domain.model.chat.ConversationKey;
import java.time.Instant;
import java.util.Optional;

public interface ConversationAppendRepository {
    Optional<AppendedMessage> appendToExisting(ConversationKey key, String content, Instant now);

    void createEmpty(ConversationKey key, String content, Instant now);
}
