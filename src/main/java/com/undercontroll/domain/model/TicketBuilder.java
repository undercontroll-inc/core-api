package com.undercontroll.domain.model;

import com.undercontroll.domain.model.ticket.TicketOrigin;
import com.undercontroll.domain.model.ticket.TicketStatus;
import java.time.Instant;
import java.util.UUID;

public final class TicketBuilder {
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

    TicketBuilder() {
    }

    public TicketBuilder id(final UUID id) {
        this.id = id;
        return this;
    }

    public TicketBuilder clientReportId(final UUID clientReportId) {
        this.clientReportId = clientReportId;
        return this;
    }

    public TicketBuilder origin(final TicketOrigin origin) {
        this.origin = origin;
        return this;
    }

    public TicketBuilder status(final TicketStatus status) {
        this.status = status;
        return this;
    }

    public TicketBuilder closedBy(final Integer closedBy) {
        this.closedBy = closedBy;
        return this;
    }

    public TicketBuilder resolution(final String resolution) {
        this.resolution = resolution;
        return this;
    }

    public TicketBuilder userId(final Integer userId) {
        this.userId = userId;
        return this;
    }

    public TicketBuilder userPhone(final String userPhone) {
        this.userPhone = userPhone;
        return this;
    }

    public TicketBuilder userEmail(final String userEmail) {
        this.userEmail = userEmail;
        return this;
    }

    public TicketBuilder content(final String content) {
        this.content = content;
        return this;
    }

    public TicketBuilder screenOpened(final String screenOpened) {
        this.screenOpened = screenOpened;
        return this;
    }

    public TicketBuilder os(final String os) {
        this.os = os;
        return this;
    }

    public TicketBuilder deviceModel(final String deviceModel) {
        this.deviceModel = deviceModel;
        return this;
    }

    public TicketBuilder appVersion(final String appVersion) {
        this.appVersion = appVersion;
        return this;
    }

    public TicketBuilder stackTrace(final String stackTrace) {
        this.stackTrace = stackTrace;
        return this;
    }

    public TicketBuilder openedAt(final Instant openedAt) {
        this.openedAt = openedAt;
        return this;
    }

    public TicketBuilder closedAt(final Instant closedAt) {
        this.closedAt = closedAt;
        return this;
    }

    public Ticket build() {
        return new Ticket(this.id, this.clientReportId, this.origin, this.status, this.closedBy, this.resolution, this.userId, this.userPhone, this.userEmail, this.content, this.screenOpened, this.os, this.deviceModel, this.appVersion, this.stackTrace, this.openedAt, this.closedAt);
    }

    @Override
    public java.lang.String toString() {
        return "TicketBuilder(id=" + this.id + ", clientReportId=" + this.clientReportId + ", origin=" + this.origin + ", status=" + this.status + ", closedBy=" + this.closedBy + ", resolution=" + this.resolution + ", userId=" + this.userId + ", userPhone=" + this.userPhone + ", userEmail=" + this.userEmail + ", content=" + this.content + ", screenOpened=" + this.screenOpened + ", os=" + this.os + ", deviceModel=" + this.deviceModel + ", appVersion=" + this.appVersion + ", stackTrace=" + this.stackTrace + ", openedAt=" + this.openedAt + ", closedAt=" + this.closedAt + ")";
    }
}
