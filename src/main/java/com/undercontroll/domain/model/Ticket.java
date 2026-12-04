package com.undercontroll.domain.model;

import com.undercontroll.domain.model.ticket.TicketOrigin;
import com.undercontroll.domain.model.ticket.TicketStatus;
import java.time.Instant;
import java.util.UUID;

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

    public static TicketBuilder builder() {
        return new TicketBuilder();
    }

    public UUID getId() {
        return this.id;
    }

    public UUID getClientReportId() {
        return this.clientReportId;
    }

    public TicketOrigin getOrigin() {
        return this.origin;
    }

    public TicketStatus getStatus() {
        return this.status;
    }

    public Integer getClosedBy() {
        return this.closedBy;
    }

    public String getResolution() {
        return this.resolution;
    }

    public Integer getUserId() {
        return this.userId;
    }

    public String getUserPhone() {
        return this.userPhone;
    }

    public String getUserEmail() {
        return this.userEmail;
    }

    public String getContent() {
        return this.content;
    }

    public String getScreenOpened() {
        return this.screenOpened;
    }

    public String getOs() {
        return this.os;
    }

    public String getDeviceModel() {
        return this.deviceModel;
    }

    public String getAppVersion() {
        return this.appVersion;
    }

    public String getStackTrace() {
        return this.stackTrace;
    }

    public Instant getOpenedAt() {
        return this.openedAt;
    }

    public Instant getClosedAt() {
        return this.closedAt;
    }

    public void setId(final UUID id) {
        this.id = id;
    }

    public void setClientReportId(final UUID clientReportId) {
        this.clientReportId = clientReportId;
    }

    public void setOrigin(final TicketOrigin origin) {
        this.origin = origin;
    }

    public void setStatus(final TicketStatus status) {
        this.status = status;
    }

    public void setClosedBy(final Integer closedBy) {
        this.closedBy = closedBy;
    }

    public void setResolution(final String resolution) {
        this.resolution = resolution;
    }

    public void setUserId(final Integer userId) {
        this.userId = userId;
    }

    public void setUserPhone(final String userPhone) {
        this.userPhone = userPhone;
    }

    public void setUserEmail(final String userEmail) {
        this.userEmail = userEmail;
    }

    public void setContent(final String content) {
        this.content = content;
    }

    public void setScreenOpened(final String screenOpened) {
        this.screenOpened = screenOpened;
    }

    public void setOs(final String os) {
        this.os = os;
    }

    public void setDeviceModel(final String deviceModel) {
        this.deviceModel = deviceModel;
    }

    public void setAppVersion(final String appVersion) {
        this.appVersion = appVersion;
    }

    public void setStackTrace(final String stackTrace) {
        this.stackTrace = stackTrace;
    }

    public void setOpenedAt(final Instant openedAt) {
        this.openedAt = openedAt;
    }

    public void setClosedAt(final Instant closedAt) {
        this.closedAt = closedAt;
    }

    public Ticket(final UUID id, final UUID clientReportId, final TicketOrigin origin, final TicketStatus status, final Integer closedBy, final String resolution, final Integer userId, final String userPhone, final String userEmail, final String content, final String screenOpened, final String os, final String deviceModel, final String appVersion, final String stackTrace, final Instant openedAt, final Instant closedAt) {
        this.id = id;
        this.clientReportId = clientReportId;
        this.origin = origin;
        this.status = status;
        this.closedBy = closedBy;
        this.resolution = resolution;
        this.userId = userId;
        this.userPhone = userPhone;
        this.userEmail = userEmail;
        this.content = content;
        this.screenOpened = screenOpened;
        this.os = os;
        this.deviceModel = deviceModel;
        this.appVersion = appVersion;
        this.stackTrace = stackTrace;
        this.openedAt = openedAt;
        this.closedAt = closedAt;
    }

    public Ticket() {
    }
}
