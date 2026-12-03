package com.undercontroll.infrastructure.scheduling;

import com.undercontroll.infrastructure.persistence.adapter.DeliveryClaim;
import io.micrometer.observation.Observation;
import io.micrometer.observation.ObservationRegistry;
import com.undercontroll.application.port.out.TicketNotificationGateway;
import com.undercontroll.domain.model.ticket.DeliveryState;
import com.undercontroll.infrastructure.persistence.adapter.TicketDeliveryQueue;
import io.micrometer.core.instrument.*;
import lombok.extern.slf4j.Slf4j;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;
import java.util.concurrent.atomic.AtomicLong;

@Slf4j
@Component
public class TicketNotificationWorker {
    private final TicketDeliveryQueue deliveryQueue;
    private final TicketNotificationGateway ticketNotificationPort;
    private final MeterRegistry meterRegistry;
    private final ObservationRegistry observationRegistry;
    private final AtomicLong pending;
    private final AtomicLong oldest;

    public TicketNotificationWorker(TicketDeliveryQueue deliveryQueue, TicketNotificationGateway ticketNotificationPort, MeterRegistry meterRegistry,
            ObservationRegistry observationRegistry) {
        this.observationRegistry = observationRegistry;
        this.deliveryQueue = deliveryQueue;
        this.ticketNotificationPort = ticketNotificationPort;
        this.meterRegistry = meterRegistry;
        pending = meterRegistry.gauge("ticket.delivery.pending", new AtomicLong());
        oldest = meterRegistry.gauge("ticket.delivery.oldest.seconds", new AtomicLong());
    }

    @Scheduled(fixedDelayString = "${undercontroll.ticket.poll-interval:5s}", scheduler = "ticketScheduler")
    public void dispatch() {
        for (int i = 0; i < 10 && !Thread.currentThread().isInterrupted(); i++) {
            var next = deliveryQueue.claim();
            if (next.isEmpty()) break;
            var claim = next.get();
            var observation = Observation.createNotStarted("ticket.slack.send", observationRegistry)
                    .highCardinalityKeyValue("ticket.id", claim.ticket().getId().toString());
            observation.observe(() -> send(claim, observation));
        }
        var backlog = deliveryQueue.backlog();
        pending.set(backlog.count());
        oldest.set(backlog.oldestSeconds());
    }

    private void send(DeliveryClaim claim, Observation observation) {
        var sample = Timer.start(meterRegistry);
        var result = ticketNotificationPort.send(claim.ticket());
        observation.lowCardinalityKeyValue("outcome", result.outcome().name());
        sample.stop(meterRegistry.timer("ticket.delivery.attempt", "outcome", result.outcome().name()));
        deliveryQueue.finish(claim, result).ifPresent(state -> {
            if (state == DeliveryState.FAILED) meterRegistry.counter("ticket.delivery.failed").increment();
            var entry = switch (state) {
                case FAILED -> log.atError();
                case PENDING -> log.atWarn();
                default -> log.atInfo();
            };
            entry.addKeyValue("event", "ticket.slack.attempt").addKeyValue("ticketId", claim.ticket().getId())
                    .addKeyValue("outcome", state).addKeyValue("reason", result.reason()).log("Slack delivery attempt finished");
        });
    }
}
