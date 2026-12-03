package com.undercontroll.infrastructure.rest.slack;

import com.undercontroll.application.port.out.TicketNotificationPort;
import com.undercontroll.domain.model.Ticket;
import com.undercontroll.domain.model.ticket.NotificationAttempt;
import com.undercontroll.domain.model.ticket.NotificationOutcome;
import com.undercontroll.infrastructure.mapper.TicketSlackMapper;
import com.undercontroll.infrastructure.rest.RestHttpClient;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;
import java.io.IOException;
import java.net.URI;
import java.net.http.*;
import java.time.Duration;

@Component
public class SlackTicketNotifier implements TicketNotificationPort {

    private final RestHttpClient restHttpClient;
    private final String webhook;
    private final TicketSlackMapper ticketSlackMapper;
    private final Duration timeout;

    public SlackTicketNotifier(@Value("${undercontroll.ticket.webhook-url:}") String webhook,
            @Value("${undercontroll.ticket.http-timeout:5s}") Duration timeout, TicketSlackMapper ticketSlackMapper, RestHttpClient restHttpClient) {
        this.webhook = webhook;
        this.timeout = timeout;
        this.ticketSlackMapper = ticketSlackMapper;
        this.restHttpClient = restHttpClient;
    }

    @Override
    public NotificationAttempt send(Ticket ticket) {
        try {
            var response = restHttpClient.postJson(URI.create(webhook), ticketSlackMapper.toSlackMessage(ticket), timeout);
            int status = response.statusCode();
            if (status >= 200 && status < 300) return new NotificationAttempt(NotificationOutcome.SENT, Duration.ZERO, "http_" + status);
            if (status == 429 || status >= 500) {
                var after = response.headers().firstValue("Retry-After").orElse("0");
                long seconds;
                try {
                    seconds = Long.parseLong(after);
                } catch (NumberFormatException ignored) {
                    seconds = 0;
                }
                return new NotificationAttempt(NotificationOutcome.RETRY, Duration.ofSeconds(Math.clamp(seconds, 0, Integer.MAX_VALUE)), "http_" + status);
            }
            return new NotificationAttempt(NotificationOutcome.FAILED, Duration.ZERO, "http_" + status);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            return new NotificationAttempt(NotificationOutcome.RETRY, Duration.ZERO, "interrupted");
        } catch (IOException e) {
            return new NotificationAttempt(NotificationOutcome.RETRY, Duration.ZERO, e.getClass().getSimpleName());
        } catch (IllegalArgumentException ignored) {
            return new NotificationAttempt(NotificationOutcome.FAILED, Duration.ZERO, "invalid_webhook");
        }
    }
}
