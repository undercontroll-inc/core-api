package com.undercontroll.infrastructure.persistence.adapter;

import com.undercontroll.application.usecase.transaction.TicketTransactions;

import com.undercontroll.application.usecase.transaction.TicketDeliveryTransactions;

import com.undercontroll.domain.repository.UserRepository;
import com.undercontroll.domain.model.Ticket;
import com.undercontroll.domain.model.User;
import com.undercontroll.application.dto.ticket.CreateTicketCommand;
import com.undercontroll.domain.model.ticket.DeliveryState;
import com.undercontroll.domain.model.ticket.NotificationAttempt;
import com.undercontroll.domain.model.ticket.NotificationOutcome;
import com.undercontroll.domain.model.ticket.TicketOrigin;
import com.undercontroll.domain.model.ticket.TicketStatus;
import com.undercontroll.application.usecase.ticket.CreateTicketService;
import com.undercontroll.infrastructure.config.ClockConfig;
import com.undercontroll.infrastructure.persistence.mapper.TicketMapperImpl;
import com.undercontroll.infrastructure.persistence.entity.UserJpaEntity;
import com.undercontroll.infrastructure.persistence.repository.UserJpaRepository;
import com.undercontroll.infrastructure.scheduling.TicketNotificationWorker;
import io.micrometer.core.instrument.simple.SimpleMeterRegistry;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.jdbc.AutoConfigureTestDatabase;
import org.springframework.boot.test.autoconfigure.orm.jpa.DataJpaTest;
import org.springframework.context.annotation.Import;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.transaction.support.TransactionTemplate;
import com.undercontroll.application.usecase.ticket.DispatchTicketNotificationsService;
import com.undercontroll.infrastructure.metrics.TicketDeliveryGatewayAdapter;
import java.time.*;
import java.util.*;
import java.util.concurrent.*;
import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.Mockito.*;

@DataJpaTest(showSql = false)
@AutoConfigureTestDatabase(replace = AutoConfigureTestDatabase.Replace.NONE)
@Transactional(propagation = Propagation.NOT_SUPPORTED)
@Import({TicketRepositoryAdapter.class, TicketTransactions.class, TicketDeliveryRepositoryAdapter.class, TicketDeliveryTransactions.class, TicketMapperImpl.class, ClockConfig.class})
class TicketWorkflowTest {
    @Autowired TicketTransactions ticketGateway;
    @Autowired TicketDeliveryTransactions deliveryQueue;
    @Autowired UserJpaRepository userRepository;
    @Autowired JdbcTemplate jdbc;

    @Autowired TransactionTemplate transaction;

    @AfterEach
    void cleanTickets() {
        jdbc.update("delete from ticket_delivery");
        jdbc.update("delete from support_ticket");
    }

    @Test
    void mobileToSupportWithAnUnavailableWebhook() {
        var user = userRepository.save(new UserJpaEntity());
        var profile = User.builder().id(user.getId()).email("support-test@example.org").build();
        var userGateway = mock(UserRepository.class);
        when(userGateway.findById(user.getId())).thenReturn(Optional.of(profile));
        var service = new CreateTicketService(ticketGateway, userGateway, user::getId, Clock.systemUTC());
        var manual = new CreateTicketCommand("Cannot open order", "Orders", "Android", null, "1", null, null, UUID.randomUUID());
        var automatic = new CreateTicketCommand(null, null, "Android", null, "1",
                "Authorization: Bearer hidden-secret\nerror: password=hidden-secret", com.undercontroll.application.dto.ticket.TicketOrigin.AUTOMATIC, UUID.randomUUID());

        transaction.executeWithoutResult(tx -> {
            service.execute(manual);
            tx.setRollbackOnly();
        });
        assertThat(ticketGateway.list(null, 0, 10)).isEmpty();
        assertThat(deliveryQueue.backlog().count()).isZero();
        var first = service.execute(manual);
        var second = service.execute(automatic);
        assertThat(service.execute(manual).receipt()).isEqualTo(first.receipt());
        assertThat(ticketGateway.detail(second.receipt().id()).ticket().getStackTrace()).doesNotContain("hidden-secret");
        var result = new java.util.concurrent.atomic.AtomicReference<>(NotificationOutcome.RETRY);
        var meters = new SimpleMeterRegistry();
        var delivery = new TicketDeliveryGatewayAdapter(t -> new NotificationAttempt(result.get(), Duration.ZERO),
                meters, io.micrometer.observation.ObservationRegistry.NOOP);
        var worker = new TicketNotificationWorker(new DispatchTicketNotificationsService(deliveryQueue, delivery), meters);
        worker.dispatch();
        assertThat(deliveryQueue.backlog().count()).isEqualTo(2);
        assertThat(ticketGateway.list(TicketStatus.OPEN, 0, 10)).hasSize(2);
        result.set(NotificationOutcome.SENT);
        jdbc.update("update ticket_delivery set due_at = created_at");
        worker.dispatch();
        assertThat(deliveryQueue.backlog().count()).isZero();
        assertThat(ticketGateway.detail(first.receipt().id()).deliveryStatus()).isEqualTo("SENT");
        assertThat(ticketGateway.close(first.receipt().id(), user.getId(), "Fixed", Instant.now()).ticket().getUserEmail())
                .isEqualTo(profile.getEmail());

        var empty = new CreateTicketCommand(null, null, null, null, null, null, null, null);
        assertThatThrownBy(() -> service.execute(empty)).isInstanceOf(com.undercontroll.domain.exception.InvalidTicketException.class);
        profile.setEmail(null);
        var newReport = new CreateTicketCommand("Problem", null, null, null, null, null, null, null);
        assertThatThrownBy(() -> service.execute(newReport)).hasMessageContaining("phone number or email");
    }

    @Test
    void concurrentReportsRecoveryAndClosure() throws Exception {
        var user = userRepository.save(new UserJpaEntity());
        var report = UUID.randomUUID();
        var start = new CountDownLatch(1);
        try (var executor = Executors.newVirtualThreadPerTaskExecutor()) {
            Callable<UUID> open = () -> {
                start.await();
                return ticketGateway.open(Ticket.builder().id(UUID.randomUUID()).clientReportId(report)
                        .userId(user.getId()).userEmail("customer@example.com").content("Failure")
                        .openedAt(Instant.now()).status(TicketStatus.OPEN).origin(TicketOrigin.MANUAL).build()).receipt().id();
            };
            var first = executor.submit(open);
            var second = executor.submit(open);
            start.countDown();
            UUID id = first.get(10, TimeUnit.SECONDS);
            assertThat(second.get(10, TimeUnit.SECONDS)).isEqualTo(id);
            assertThat(ticketGateway.list(TicketStatus.OPEN, 0, 10)).extracting("id").contains(id);
            assertThat(deliveryQueue.backlog().count()).isEqualTo(1);
            var a = executor.submit(deliveryQueue::claim);
            var b = executor.submit(deliveryQueue::claim);
            var claims = java.util.stream.Stream.of(a.get(), b.get()).flatMap(Optional::stream).toList();
            assertThat(claims).hasSize(1);
            var expired = claims.getFirst();
            jdbc.update("update ticket_delivery set due_at = created_at where id = ?", id);
            var recovered = deliveryQueue.claim().orElseThrow();
            var sent = new NotificationAttempt(NotificationOutcome.SENT, Duration.ZERO);
            assertThat(deliveryQueue.finish(expired, sent)).isEmpty();
            assertThat(deliveryQueue.finish(recovered, new NotificationAttempt(NotificationOutcome.RETRY, Duration.ofSeconds(60)))).contains(DeliveryState.PENDING);
            assertThat(deliveryQueue.claim()).isEmpty();
            jdbc.update("update ticket_delivery set due_at = created_at where id = ?", id);
            assertThat(deliveryQueue.finish(deliveryQueue.claim().orElseThrow(), new NotificationAttempt(NotificationOutcome.FAILED, Duration.ZERO))).contains(DeliveryState.FAILED);
            ticketGateway.retry(id);
            assertThat(deliveryQueue.finish(deliveryQueue.claim().orElseThrow(), sent)).contains(DeliveryState.SENT);
            var closeA = executor.submit(() -> ticketGateway.close(id, 1, "A", Instant.now()).ticket());
            var closeB = executor.submit(() -> ticketGateway.close(id, 2, "B", Instant.now()).ticket());
            assertThat(closeA.get().getResolution()).isEqualTo(closeB.get().getResolution());
            assertThat(closeA.get().getClosedBy()).isEqualTo(closeB.get().getClosedBy());
            assertThat(ticketGateway.detail(id).ticket().getStatus()).isEqualTo(TicketStatus.CLOSED);
        }
    }
}
