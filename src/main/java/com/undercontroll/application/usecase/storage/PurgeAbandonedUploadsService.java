package com.undercontroll.application.usecase.storage;

import com.undercontroll.application.port.out.ObjectStorageGateway;
import com.undercontroll.domain.repository.UploadIntentRepository;
import com.undercontroll.domain.model.storage.UploadIntent;
import lombok.RequiredArgsConstructor;
import java.time.Clock;
import java.time.Duration;
import java.util.List;
import com.undercontroll.application.port.in.storage.PurgeAbandonedUploadsUseCase;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class PurgeAbandonedUploadsService implements PurgeAbandonedUploadsUseCase {
    static final Duration GRACE = Duration.ofHours(1);
    static final int BATCH = 200;
    private final UploadIntentRepository intents;
    private final ObjectStorageGateway storage;
    private final Clock clock;

    @Override
    public int execute() {
        List<UploadIntent> expired = intents.findExpiredPending(clock.instant().minus(GRACE), BATCH);
        for (UploadIntent intent : expired) {
            storage.delete(intent.area(), intent.objectKey());
            intents.delete(intent.id());
        }
        return expired.size();
    }
}
