package com.undercontroll.infrastructure.persistence.adapter;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.sun.net.httpserver.HttpServer;
import com.undercontroll.domain.model.Ticket;
import com.undercontroll.domain.model.ticket.NotificationOutcome;
import com.undercontroll.domain.model.ticket.TicketOrigin;
import com.undercontroll.infrastructure.client.slack.TicketSlackMapper;
import com.undercontroll.infrastructure.client.RestHttpClient;
import com.undercontroll.infrastructure.client.slack.SlackTicketNotificationGatewayAdapter;
import org.junit.jupiter.api.Test;
import java.net.InetSocketAddress;
import java.nio.charset.StandardCharsets;
import java.time.*;
import java.util.UUID;
import java.util.concurrent.atomic.*;
import static org.assertj.core.api.Assertions.assertThat;

class TicketWebhookTest {
    @Test
    void rendersSafeBlocksAndClassifiesResponses() throws Exception {
        var server = HttpServer.create(new InetSocketAddress("127.0.0.1", 0), 0);
        var status = new AtomicInteger(200);
        var body = new AtomicReference<String>();
        server.createContext("/", exchange -> {
            try (exchange) {
                body.set(new String(exchange.getRequestBody().readAllBytes(), StandardCharsets.UTF_8));
                exchange.getResponseHeaders().add("Retry-After", "120");
                exchange.sendResponseHeaders(status.get(), -1);
            }
        });
        server.start();
        try {
            var json = new ObjectMapper();
            String url = "http://127.0.0.1:" + server.getAddress().getPort();
            var sender = new SlackTicketNotificationGatewayAdapter(url, Duration.ofSeconds(3), new TicketSlackMapper(), new RestHttpClient(json));
            var ticket = Ticket.builder().id(UUID.randomUUID()).openedAt(Instant.EPOCH)
                    .content("<!channel>").userEmail("user@example.org").origin(TicketOrigin.MANUAL).build();
            assertThat(sender.send(ticket).outcome()).isEqualTo(NotificationOutcome.SENT);
            var section = json.readTree(body.get()).path("blocks").get(2).path("text");
            assertThat(section.path("type").asText()).isEqualTo("plain_text");
            assertThat(section.path("text").asText()).contains("<!channel>");
            assertThat(body.get()).contains(ticket.getId().toString(), ticket.getUserEmail(), "1970-01-01");
            status.set(429);
            var limited = sender.send(ticket);
            assertThat(limited.outcome()).isEqualTo(NotificationOutcome.RETRY);
            assertThat(limited.retryAfter()).isEqualTo(Duration.ofSeconds(120));
            status.set(500);
            assertThat(sender.send(ticket).outcome()).isEqualTo(NotificationOutcome.RETRY);
            status.set(403);
            assertThat(sender.send(ticket).outcome()).isEqualTo(NotificationOutcome.FAILED);
            server.createContext("/slow", exchange -> {
                try (exchange) {
                    try { Thread.sleep(200); } catch (InterruptedException e) { Thread.currentThread().interrupt(); }
                }
            });
            var slow = new SlackTicketNotificationGatewayAdapter(url + "/slow", Duration.ofMillis(50), new TicketSlackMapper(), new RestHttpClient(json));
            assertThat(slow.send(ticket).outcome()).isEqualTo(NotificationOutcome.RETRY);
        } finally {
            server.stop(0);
        }
    }
}
