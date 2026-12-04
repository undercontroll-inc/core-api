package com.undercontroll.infrastructure.persistence.repository;

import com.undercontroll.domain.model.ticket.TicketStatus;
import com.undercontroll.domain.model.ticket.TicketSummary;
import com.undercontroll.infrastructure.persistence.entity.TicketJpaEntity;
import jakarta.persistence.LockModeType;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Repository
public interface TicketJpaRepository extends JpaRepository<TicketJpaEntity, UUID> {
    List<TicketSummary> findAllProjectedByOrderByOpenedAtDescIdDesc(Pageable pageable);
    List<TicketSummary> findByStatusOrderByOpenedAtDescIdDesc(TicketStatus status, Pageable pageable);

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("select t from TicketJpaEntity t where t.id = :id")
    Optional<TicketJpaEntity> findByIdForUpdate(UUID id);

    Optional<TicketJpaEntity> findByUserIdAndClientReportId(Integer userId, UUID clientReportId);
}
