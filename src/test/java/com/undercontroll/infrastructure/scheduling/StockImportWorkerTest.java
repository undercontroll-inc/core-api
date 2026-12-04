package com.undercontroll.infrastructure.scheduling;

import com.undercontroll.application.usecase.stockimport.PurgeStockImportFilesService;
import com.undercontroll.application.usecase.chat.PurgeDeletedConversationsService;
import com.undercontroll.application.port.in.stockimport.ProcessStockImportsUseCase;
import com.undercontroll.application.port.out.ObjectStorageGateway;
import com.undercontroll.domain.model.stockimport.StockImport;
import com.undercontroll.domain.model.storage.StorageArea;
import com.undercontroll.domain.repository.StockImportRepository;
import com.undercontroll.domain.repository.ConversationRepository;
import java.time.Clock;
import java.time.Duration;
import java.time.Instant;
import java.time.ZoneOffset;
import java.util.List;
import org.junit.jupiter.api.Test;

import static org.mockito.Mockito.*;

class StockImportWorkerTest {
    private final ProcessStockImportsUseCase process = mock(ProcessStockImportsUseCase.class);
    private final StockImportRepository imports = mock(StockImportRepository.class);
    private final ObjectStorageGateway storage = mock(ObjectStorageGateway.class);
    private final Clock clock = Clock.fixed(Instant.parse("2026-11-20T10:00:00Z"), ZoneOffset.UTC);
    private final Duration retention = Duration.ofDays(30);
    private final StockImportWorkerAdapter worker = new StockImportWorkerAdapter(process,
            new PurgeStockImportFilesService(imports, storage, clock), Runnable::run, retention);

    @Test
    void drainsBatchesAndAcceptsDispatchAfterFailure() {
        when(process.execute()).thenReturn(2).thenThrow(new IllegalStateException("unavailable")).thenReturn(1, 0);
        worker.work();
        worker.dispatch();
        verify(process, times(4)).execute();
    }

    @Test
    void marksAFilePurgedOnlyAfterStorageDeletion() {
        Instant before = clock.instant().minus(retention);
        var file = StockImport.builder().id(17L).storageKey("imports/example").build();
        when(imports.findStoredFilesToPurge(before, 200)).thenReturn(List.of(file));
        worker.purge();
        var ordered = inOrder(imports, storage);
        ordered.verify(imports).purgeLegacyFiles(before);
        ordered.verify(storage).delete(StorageArea.STOCK_IMPORTS, "imports/example");
        ordered.verify(imports).markFilePurged(17L, clock.instant());
    }

    @Test
    void drainsHistoryUntilThereAreNoMoreExpiredConversations() {
        var conversations = mock(ConversationRepository.class);
        Instant before = clock.instant().minus(retention);
        when(conversations.purgeDeleted(before)).thenReturn(200, 5, 0);
        new ChatHistoryPurgeJob(new PurgeDeletedConversationsService(conversations, clock), retention).purge();
        verify(conversations, times(3)).purgeDeleted(before);
    }
}
