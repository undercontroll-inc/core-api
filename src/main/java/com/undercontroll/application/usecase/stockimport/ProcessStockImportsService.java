package com.undercontroll.application.usecase.stockimport;

import com.undercontroll.domain.repository.StockImportRepository;
import com.undercontroll.domain.model.stockimport.StockImport;
import com.undercontroll.application.port.in.stockimport.ProcessStockImportsUseCase;
import com.undercontroll.application.port.in.stockimport.RunStockImportUseCase;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import java.time.Clock;
import java.time.Duration;
import java.time.Instant;
import java.util.Optional;
import java.util.UUID;

@Service
public class ProcessStockImportsService implements ProcessStockImportsUseCase {

    static final int BATCH_SIZE = 3;

    private final StockImportRepository stockImportGateway;
    private final RunStockImportUseCase runStockImportPort;
    private final Duration leaseDuration;
    private final Clock clock;
    private final String owner = "stock-import-" + UUID.randomUUID();

    public ProcessStockImportsService(
            StockImportRepository stockImportGateway,
            RunStockImportUseCase runStockImportPort,
            @Value("${undercontroll.ai.stock-import.lease-duration:3m}") Duration leaseDuration,
            Clock clock
    ) {
        this.stockImportGateway = stockImportGateway;
        this.runStockImportPort = runStockImportPort;
        this.leaseDuration = leaseDuration;
        this.clock = clock;
    }

    @Override
    public int execute() {
        int processed = 0;
        for (Long importId : stockImportGateway.findRunnable(clock.instant(), BATCH_SIZE)) {
            Instant now = clock.instant();
            Optional<StockImport> leased = stockImportGateway.tryAcquire(importId, owner, now, now.plus(leaseDuration));
            if (leased.isEmpty()) {
                continue;
            }
            runStockImportPort.execute(leased.get(), owner);
            processed++;
        }
        return processed;
    }
}
