package com.undercontroll.domain.model;

import com.undercontroll.domain.model.auth.PasswordEventStatus;
import com.undercontroll.domain.model.auth.PasswordEventType;
import java.time.LocalDateTime;
import java.util.UUID;

public final class PasswordEventBuilder {
    private UUID id;
    private PasswordEventType type;
    private PasswordEventStatus status;
    private String value;
    private String userPhone;
    private String userAgent;
    private LocalDateTime createdAt;

    PasswordEventBuilder() {
    }

    public PasswordEventBuilder id(final UUID id) {
        this.id = id;
        return this;
    }

    public PasswordEventBuilder type(final PasswordEventType type) {
        this.type = type;
        return this;
    }

    public PasswordEventBuilder status(final PasswordEventStatus status) {
        this.status = status;
        return this;
    }

    public PasswordEventBuilder value(final String value) {
        this.value = value;
        return this;
    }

    public PasswordEventBuilder userPhone(final String userPhone) {
        this.userPhone = userPhone;
        return this;
    }

    public PasswordEventBuilder userAgent(final String userAgent) {
        this.userAgent = userAgent;
        return this;
    }

    public PasswordEventBuilder createdAt(final LocalDateTime createdAt) {
        this.createdAt = createdAt;
        return this;
    }

    public PasswordEvent build() {
        return new PasswordEvent(this.id, this.type, this.status, this.value, this.userPhone, this.userAgent, this.createdAt);
    }

    @Override
    public java.lang.String toString() {
        return "PasswordEventBuilder(id=" + this.id + ", type=" + this.type + ", status=" + this.status + ", value=" + this.value + ", userPhone=" + this.userPhone + ", userAgent=" + this.userAgent + ", createdAt=" + this.createdAt + ")";
    }
}
