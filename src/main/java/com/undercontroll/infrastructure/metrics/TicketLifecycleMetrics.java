package com.undercontroll.infrastructure.metrics;

import com.undercontroll.domain.model.event.TicketClosedEvent;
import io.micrometer.core.instrument.MeterRegistry;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;
import org.springframework.transaction.event.TransactionalEventListener;

@Slf4j
@Component
@RequiredArgsConstructor
public class TicketLifecycleMetrics {
    private final MeterRegistry meterRegistry;

    @TransactionalEventListener
    public void closed(TicketClosedEvent event) {
        meterRegistry.timer("ticket.resolution").record(event.resolutionTime());
        log.atInfo().addKeyValue("event", "ticket.closed").addKeyValue("ticketId", event.ticketId())
                .log("Ticket closed");
    }
}
