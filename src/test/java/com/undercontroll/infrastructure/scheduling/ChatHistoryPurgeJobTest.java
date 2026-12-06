package com.undercontroll.infrastructure.scheduling;

import com.undercontroll.application.port.in.chat.PurgeDeletedConversationsUseCase;
import java.time.Duration;
import org.junit.jupiter.api.Test;

import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

class ChatHistoryPurgeJobTest {
    @Test
    void resumesPurgingWithConfiguredRetentionAfterTransientFailure() {
        var retention = Duration.ofDays(7);
        var purge = mock(PurgeDeletedConversationsUseCase.class);
        when(purge.execute(retention)).thenThrow(new IllegalStateException("unavailable")).thenReturn(2);
        var job = new ChatHistoryPurgeJob(purge, retention);

        job.purge();
        job.purge();

        verify(purge, times(2)).execute(retention);
    }
}
