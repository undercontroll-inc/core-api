package com.undercontroll.application.usecase.chat;

import com.undercontroll.domain.repository.ConversationRepository;
import java.time.Clock;
import java.time.Duration;
import com.undercontroll.application.port.in.chat.PurgeDeletedConversationsUseCase;
import org.springframework.stereotype.Service;
import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class PurgeDeletedConversationsService implements PurgeDeletedConversationsUseCase {
    private final ConversationRepository conversations;
    private final Clock clock;

    @Override
    public int execute(Duration retention) {
        int purged = 0;
        int batch;
        do {
            batch = conversations.purgeDeleted(clock.instant().minus(retention));
            purged += batch;
        } while (batch > 0);
        return purged;
    }
}
