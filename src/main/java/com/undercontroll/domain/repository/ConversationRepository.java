package com.undercontroll.domain.repository;

import com.undercontroll.domain.model.chat.AppendedMessage;
import com.undercontroll.domain.model.chat.ConversationKey;
import java.time.Instant;

public interface ConversationRepository extends ConversationHistoryRepository {
    AppendedMessage appendUserMessage(ConversationKey key, String content, Instant now);
}
