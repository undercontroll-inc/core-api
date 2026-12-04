package com.undercontroll.infrastructure.persistence.adapter;

import com.undercontroll.application.usecase.storage.PurgeAbandonedUploadsService;
import com.undercontroll.application.usecase.transaction.UploadIntentTransactions;

import com.undercontroll.application.port.out.ObjectStorageGateway;
import com.undercontroll.domain.model.storage.StorageArea;
import com.undercontroll.domain.model.storage.UploadIntent;
import com.undercontroll.domain.model.storage.UploadIntentStatus;
import com.undercontroll.infrastructure.persistence.repository.StorageUploadJpaRepository;
import com.undercontroll.infrastructure.scheduling.StorageUploadSweeper;
import java.time.Clock;
import java.time.Duration;
import java.time.Instant;
import java.time.ZoneOffset;
import java.util.UUID;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.orm.jpa.DataJpaTest;
import org.springframework.context.annotation.Import;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;

@DataJpaTest(showSql = false)
@Transactional(propagation = Propagation.NOT_SUPPORTED)
@Import({UploadIntentRepositoryAdapter.class, UploadIntentTransactions.class})
class UploadIntentGatewayImplTest {

    private static final Instant NOW = Instant.parse("2026-11-08T12:00:00Z");

    @Autowired
    private UploadIntentTransactions gateway;

    @Autowired
    private StorageUploadJpaRepository repository;

    @AfterEach
    void cleanUp() {
        repository.deleteAll();
    }

    private UploadIntent pending(String key, Instant expiresAt) {
        return gateway.save(new UploadIntent(UUID.randomUUID(), StorageArea.ORDER_PHOTOS, key, 7, "12", "DEVICE", "a.jpg",
                "image/jpeg", 10, UploadIntentStatus.PENDING, expiresAt, NOW, null));
    }

    @Test
    @DisplayName("completes only once and counts only live pending uploads of the same reference")
    void lifecycle() {
        UploadIntent first = pending("order-photos/12/a.jpg", NOW.plusSeconds(300));
        pending("order-photos/12/b.jpg", NOW.plusSeconds(300));
        pending("order-photos/12/c.jpg", NOW.minusSeconds(1));

        assertEquals(2, gateway.countPending(StorageArea.ORDER_PHOTOS, "12", NOW));
        assertTrue(gateway.markCompleted(first.id(), NOW));
        assertFalse(gateway.markCompleted(first.id(), NOW));
        assertEquals(UploadIntentStatus.COMPLETED, gateway.findById(first.id()).orElseThrow().status());
        assertEquals(1, gateway.countPending(StorageArea.ORDER_PHOTOS, "12", NOW));
        assertEquals(0, gateway.countPending(StorageArea.ORDER_PHOTOS, "13", NOW));
    }

    @Test
    @DisplayName("the sweeper deletes abandoned uploads and their objects after the grace period")
    void sweep() {
        UploadIntent abandoned = pending("order-photos/12/old.jpg", NOW.minus(Duration.ofHours(2)));
        UploadIntent recent = pending("order-photos/12/new.jpg", NOW.minus(Duration.ofMinutes(10)));
        ObjectStorageGateway storage = mock(ObjectStorageGateway.class);

        new StorageUploadSweeper(new PurgeAbandonedUploadsService(gateway, storage, Clock.fixed(NOW, ZoneOffset.UTC))).sweep();

        verify(storage).delete(StorageArea.ORDER_PHOTOS, "order-photos/12/old.jpg");
        assertTrue(gateway.findById(abandoned.id()).isEmpty());
        assertTrue(gateway.findById(recent.id()).isPresent());
    }
}
