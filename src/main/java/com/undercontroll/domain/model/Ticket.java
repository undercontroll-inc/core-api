package com.undercontroll.domain.model;

import com.undercontroll.domain.model.ticket.TicketOrigin;
import com.undercontroll.domain.model.ticket.TicketStatus;
import lombok.*;
import java.time.Instant;
import java.util.UUID;

@Getter
@Setter
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class Ticket {


    private UUID id;
    private UUID clientReportId;
    private TicketOrigin origin;
    private TicketStatus status;
    private Integer closedBy;
    private String resolution;

    private Integer userId;
    private String userPhone;
    private String userEmail;
    private String content;
    private String screenOpened;
    private String os;
    private String deviceModel;
    private String appVersion;
    private String stackTrace;

    private Instant openedAt;
    private Instant closedAt;

    public void close(Integer administrator, String summary, Instant now) {
        if (status == TicketStatus.OPEN) {
            resolution = summary.strip();
            closedBy = administrator;
            closedAt = now;
            status = TicketStatus.CLOSED;
        }
    }
}
