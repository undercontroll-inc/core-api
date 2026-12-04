package com.undercontroll.infrastructure.scheduling;

import com.undercontroll.application.port.in.ticket.DispatchTicketNotificationsUseCase;
import io.micrometer.core.instrument.MeterRegistry;
import java.util.concurrent.atomic.AtomicLong;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

@Component
public class TicketNotificationWorker {
    private final DispatchTicketNotificationsUseCase dispatchNotifications;
    private final AtomicLong pending;
    private final AtomicLong oldest;

    public TicketNotificationWorker(DispatchTicketNotificationsUseCase dispatchNotifications, MeterRegistry meterRegistry) {
        this.dispatchNotifications = dispatchNotifications;
        pending = meterRegistry.gauge("ticket.delivery.pending", new AtomicLong());
        oldest = meterRegistry.gauge("ticket.delivery.oldest.seconds", new AtomicLong());
    }

    @Scheduled(fixedDelayString = "${undercontroll.ticket.poll-interval:5s}", scheduler = "ticketScheduler")
    public void dispatch() {
        var backlog = dispatchNotifications.execute();
        pending.set(backlog.count());
        oldest.set(backlog.oldestSeconds());
    }
}
