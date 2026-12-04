package com.undercontroll.infrastructure.scheduling;

import com.undercontroll.application.port.in.chat.PurgeDeletedConversationsUseCase;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;
import java.time.Duration;

@Slf4j
@Component
public class ChatHistoryPurgeJob {
    private final PurgeDeletedConversationsUseCase purgeHistory;

    private final Duration retention;

    public ChatHistoryPurgeJob(
            PurgeDeletedConversationsUseCase purgeHistory,
            @Value("${undercontroll.ai.ana.deleted-retention:30d}") Duration retention
    ) {
        this.purgeHistory = purgeHistory;
        this.retention = retention;
    }

    @Scheduled(cron = "${undercontroll.ai.ana.purge-cron:0 15 3 * * *}")
    public void purge() {
        try {
            int purged = purgeHistory.execute(retention);
            if (purged > 0) {
                log.info("Purged {} deleted conversation(s)", purged);
            }
        } catch (RuntimeException ex) {
            log.warn("Deleted conversation purge failed: {}", ex.toString());
        }
    }
}
