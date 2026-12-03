package com.undercontroll.application.usecase.transaction;

import com.undercontroll.domain.model.chat.AppendedMessage;
import com.undercontroll.domain.model.chat.ConversationKey;
import com.undercontroll.domain.repository.ConversationAppendRepository;
import java.time.Instant;
import java.util.Optional;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;

@Service
@Transactional(propagation = Propagation.REQUIRES_NEW)
public class ConversationAppendTransactions {

    private final ConversationAppendRepository entries;

    public ConversationAppendTransactions(ConversationAppendRepository entries) {
        this.entries = entries;
    }

    public Optional<AppendedMessage> appendToExisting(ConversationKey key, String content, Instant now) {
        return entries.appendToExisting(key, content, now);
    }

    public void createEmpty(ConversationKey key, String content, Instant now) {
        entries.createEmpty(key, content, now);
    }
}
