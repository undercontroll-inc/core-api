package com.undercontroll.domain.model.event;

import java.time.LocalDateTime;

public record UserCreatedEvent(
        String name,
        String email,
        LocalDateTime createdAt
) {
}
