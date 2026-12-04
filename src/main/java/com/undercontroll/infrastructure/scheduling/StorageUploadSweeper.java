package com.undercontroll.infrastructure.scheduling;

import com.undercontroll.application.port.in.storage.PurgeAbandonedUploadsUseCase;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

@Slf4j
@Component
@RequiredArgsConstructor
public class StorageUploadSweeper {
    private final PurgeAbandonedUploadsUseCase purgeUploads;

    @Scheduled(fixedDelayString = "${undercontroll.storage.sweep-interval:15m}", initialDelayString = "2m")
    public void sweep() {
        try {
            int purged = purgeUploads.execute();
            if (purged > 0) {
                log.info("Removed {} abandoned upload(s)", purged);
            }
        } catch (RuntimeException ex) {
            log.warn("Upload sweep failed: {}", ex.toString());
        }
    }
}
