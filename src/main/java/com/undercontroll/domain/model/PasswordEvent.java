package com.undercontroll.domain.model;

import com.undercontroll.domain.model.auth.PasswordEventStatus;
import com.undercontroll.domain.model.auth.PasswordEventType;
import java.time.LocalDateTime;
import java.util.UUID;

public class PasswordEvent {
    private UUID id;
    private PasswordEventType type;
    private PasswordEventStatus status;
    private String value;
    private String userPhone;
    private String userAgent;
    private LocalDateTime createdAt;

    public static PasswordEventBuilder builder() {
        return new PasswordEventBuilder();
    }

    public UUID getId() {
        return this.id;
    }

    public PasswordEventType getType() {
        return this.type;
    }

    public PasswordEventStatus getStatus() {
        return this.status;
    }

    public String getValue() {
        return this.value;
    }

    public String getUserPhone() {
        return this.userPhone;
    }

    public String getUserAgent() {
        return this.userAgent;
    }

    public LocalDateTime getCreatedAt() {
        return this.createdAt;
    }

    public void setId(final UUID id) {
        this.id = id;
    }

    public void setType(final PasswordEventType type) {
        this.type = type;
    }

    public void setStatus(final PasswordEventStatus status) {
        this.status = status;
    }

    public void setValue(final String value) {
        this.value = value;
    }

    public void setUserPhone(final String userPhone) {
        this.userPhone = userPhone;
    }

    public void setUserAgent(final String userAgent) {
        this.userAgent = userAgent;
    }

    public void setCreatedAt(final LocalDateTime createdAt) {
        this.createdAt = createdAt;
    }

    public PasswordEvent() {
    }

    public PasswordEvent(final UUID id, final PasswordEventType type, final PasswordEventStatus status, final String value, final String userPhone, final String userAgent, final LocalDateTime createdAt) {
        this.id = id;
        this.type = type;
        this.status = status;
        this.value = value;
        this.userPhone = userPhone;
        this.userAgent = userAgent;
        this.createdAt = createdAt;
    }
}
