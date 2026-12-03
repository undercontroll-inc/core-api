package com.undercontroll.infrastructure.persistence.adapter;

import java.time.Duration;
import org.springframework.context.ApplicationEventPublisher;
import com.undercontroll.domain.model.event.TicketClosedEvent;
import com.undercontroll.domain.exception.DeliveryStateConflictException;
import com.undercontroll.domain.exception.TicketNotFoundException;
import com.undercontroll.domain.exception.UserNotFoundException;
import com.undercontroll.domain.repository.TicketRepository;
import com.undercontroll.domain.model.Ticket;
import com.undercontroll.domain.model.ticket.CreateTicketResult;
import com.undercontroll.domain.model.ticket.DeliveryState;
import com.undercontroll.domain.model.ticket.TicketDetail;
import com.undercontroll.domain.model.ticket.TicketReceipt;
import com.undercontroll.domain.model.ticket.TicketStatus;
import com.undercontroll.domain.model.ticket.TicketSummary;
import com.undercontroll.infrastructure.persistence.mapper.TicketMapper;
import com.undercontroll.infrastructure.persistence.repository.TicketDeliveryJpaRepository;
import com.undercontroll.infrastructure.persistence.repository.TicketJpaRepository;
import com.undercontroll.infrastructure.persistence.repository.UserJpaRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.PageRequest;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;
import java.time.Clock;
import java.time.Instant;
import java.util.*;
import com.undercontroll.infrastructure.persistence.entity.TicketJpaEntity;
import com.undercontroll.infrastructure.persistence.entity.TicketDeliveryJpaEntity;

@Component
@RequiredArgsConstructor
@Transactional
public class TicketRepositoryAdapter implements TicketRepository {

    private final UserJpaRepository userRepository;
    private final TicketDeliveryJpaRepository deliveryRepository;
    private final TicketJpaRepository ticketRepository;
    private final TicketMapper ticketMapper;
    private final Clock clock;
    private final ApplicationEventPublisher eventPublisher;

    @Override
    public Optional<CreateTicketResult> existing(Integer userId, UUID reportId) {
        return ticketRepository.findByUserIdAndClientReportId(userId, reportId).map(t -> result(t, false));
    }

    @Override
    public CreateTicketResult open(Ticket ticket) {
        if (ticket.getClientReportId() != null) {
            userRepository.findByIdForUpdate(ticket.getUserId()).orElseThrow(() -> new UserNotFoundException("User not found"));
            var saved = existing(ticket.getUserId(), ticket.getClientReportId());
            if (saved.isPresent()) return saved.get();
        }
        var entity = ticketMapper.toEntity(ticket);
        ticketRepository.save(entity);
        deliveryRepository.save(new TicketDeliveryJpaEntity(entity.getId(), entity.getOpenedAt()));
        return result(entity, true);
    }

    private CreateTicketResult result(TicketJpaEntity entity, boolean created) {
        return new CreateTicketResult(new TicketReceipt(entity.getId(), entity.getStatus(), entity.getOpenedAt()), created);
    }

    @Override
    public List<TicketSummary> list(TicketStatus status, int page, int size) {
        var pageable = PageRequest.of(page, size);
        return status == null ? ticketRepository.findAllProjectedByOrderByOpenedAtDescIdDesc(pageable)
                : ticketRepository.findByStatusOrderByOpenedAtDescIdDesc(status, pageable);
    }

    @Override
    public TicketDetail detail(UUID id) {
        var ticket = ticketRepository.findById(id).orElseThrow(this::notFound);
        return new TicketDetail(ticketMapper.toDomain(ticket), deliveryRepository.findById(id).orElseThrow(this::notFound).getState().name());
    }

    @Override
    public TicketDetail close(UUID id, Integer administrator, String resolution, Instant now) {
        var entity = ticketRepository.findByIdForUpdate(id).orElseThrow(this::notFound);
        var ticket = ticketMapper.toDomain(entity);
        if (ticket.getStatus() == TicketStatus.CLOSED) return detail(id);
        ticket.close(administrator, resolution, now);
        ticketRepository.save(ticketMapper.toEntity(ticket));
        eventPublisher.publishEvent(new TicketClosedEvent(id,
                Duration.between(ticket.getOpenedAt(), ticket.getClosedAt())));
        return detail(id);
    }

    @Override
    public void retry(UUID id) {
        var delivery = deliveryRepository.findByIdForUpdate(id)
                .orElseThrow(this::notFound);

        if (delivery.getState() != DeliveryState.FAILED) {
            throw new DeliveryStateConflictException("Only failed notifications can be requeued");
        }
        delivery.reset(clock.instant());
    }

    private TicketNotFoundException notFound() {
        return new TicketNotFoundException("Ticket not found");
    }
}
