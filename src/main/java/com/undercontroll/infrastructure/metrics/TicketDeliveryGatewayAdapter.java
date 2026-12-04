package com.undercontroll.infrastructure.metrics;

import com.undercontroll.application.port.out.TicketDeliveryGateway;
import com.undercontroll.application.port.out.TicketNotificationGateway;
import com.undercontroll.domain.model.Ticket;
import com.undercontroll.domain.model.ticket.DeliveryState;
import com.undercontroll.domain.model.ticket.NotificationAttempt;
import io.micrometer.core.instrument.MeterRegistry;
import io.micrometer.core.instrument.Timer;
import io.micrometer.observation.Observation;
import io.micrometer.observation.ObservationRegistry;
import java.util.Optional;
import java.util.function.Function;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

@Slf4j
@Component
@RequiredArgsConstructor
public class TicketDeliveryGatewayAdapter implements TicketDeliveryGateway {
    private final TicketNotificationGateway ticketNotificationPort;
    private final MeterRegistry meterRegistry;
    private final ObservationRegistry observationRegistry;

    @Override
    public void send(Ticket ticket, Function<NotificationAttempt, Optional<DeliveryState>> finish) {
        var observation = Observation.createNotStarted("ticket.slack.send", observationRegistry)
                .highCardinalityKeyValue("ticket.id", ticket.getId().toString());
        observation.observe(() -> send(ticket, finish, observation));
    }

    private void send(Ticket ticket, Function<NotificationAttempt, Optional<DeliveryState>> finish, Observation observation) {
        var sample = Timer.start(meterRegistry);
        var result = ticketNotificationPort.send(ticket);
        observation.lowCardinalityKeyValue("outcome", result.outcome().name());
        sample.stop(meterRegistry.timer("ticket.delivery.attempt", "outcome", result.outcome().name()));
        finish.apply(result).ifPresent(state -> {
            if (state == DeliveryState.FAILED) meterRegistry.counter("ticket.delivery.failed").increment();
            var entry = switch (state) {
                case FAILED -> log.atError();
                case PENDING -> log.atWarn();
                default -> log.atInfo();
            };
            entry.addKeyValue("event", "ticket.slack.attempt").addKeyValue("ticketId", ticket.getId())
                    .addKeyValue("outcome", state).addKeyValue("reason", result.reason()).log("Slack delivery attempt finished");
        });
    }
}
