package com.undercontroll.infrastructure.persistence.repository;

import com.undercontroll.infrastructure.persistence.entity.TicketDeliveryJpaEntity;
import jakarta.persistence.LockModeType;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;
import java.time.Instant;
import java.util.Optional;
import java.util.UUID;

@Repository
public interface TicketDeliveryJpaRepository extends JpaRepository<TicketDeliveryJpaEntity, UUID> {
    @Query(value = """
            select * from ticket_delivery where state in ('PENDING','SENDING') and due_at <= :now
            order by due_at, id limit 1 for update skip locked
            """, nativeQuery = true)
    Optional<TicketDeliveryJpaEntity> findNextForUpdate(Instant now);

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("select d from TicketDelivery d where d.id = :id")
    Optional<TicketDeliveryJpaEntity> findByIdForUpdate(UUID id);

    @Query("select new com.undercontroll.infrastructure.persistence.repository.DeliveryQueueStats(count(d), min(d.createdAt)) from TicketDelivery d where d.state in (PENDING,SENDING)")
    DeliveryQueueStats backlog();
}
