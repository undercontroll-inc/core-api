package com.undercontroll.infrastructure.persistence.entity;

import com.undercontroll.domain.model.auth.PasswordEventStatus;
import com.undercontroll.domain.model.auth.PasswordEventType;
import java.time.LocalDateTime;
import java.util.UUID;
import lombok.Setter;
import lombok.experimental.Accessors;

@Setter
@Accessors(fluent = true, chain = true)
public final class PasswordEventJpaEntityBuilder {
    private UUID id;
    private PasswordEventType type;
    private PasswordEventStatus status;
    private String value;
    private String userPhone;
    private String userAgent;
    private LocalDateTime createdAt;

    PasswordEventJpaEntityBuilder() {}

    public PasswordEventJpaEntity build() {
        return new PasswordEventJpaEntity(
                id,
                type,
                status,
                value,
                userPhone,
                userAgent,
                createdAt);
    }
}
