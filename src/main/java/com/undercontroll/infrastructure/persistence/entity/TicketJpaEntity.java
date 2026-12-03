package com.undercontroll.infrastructure.persistence.entity;

import com.undercontroll.domain.model.ticket.TicketOrigin;
import com.undercontroll.domain.model.ticket.TicketStatus;
import jakarta.persistence.*;
import lombok.*;
import java.time.Instant;
import java.util.UUID;

@Entity
@Table(name = "support_ticket", uniqueConstraints = @UniqueConstraint(columnNames = {"user_id","client_report_id"}),
       indexes = @Index(columnList = "status,opened_at,id"))
@Getter
@Setter
public class TicketJpaEntity {
    @Id
    private UUID id;
    private UUID clientReportId;
    @Enumerated(EnumType.STRING)
    private TicketOrigin origin;
    @Enumerated(EnumType.STRING)
    private TicketStatus status;
    private Integer closedBy;
    @Column(length = 2000)
    private String resolution;

    private Integer userId;
    private String userPhone;
    private String userEmail;
    @Column(length = 4000)
    private String content;
    private String screenOpened;
    private String os;
    private String deviceModel;
    private String appVersion;
    @Column(length = 16000)
    private String stackTrace;

    private Instant openedAt;
    private Instant closedAt;

}
