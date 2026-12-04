package com.undercontroll.presentation.rest.response.announcement;

import com.undercontroll.application.dto.announcement.AnnouncementType;
import java.time.LocalDateTime;

public record AnnouncementDto(
        Integer id,
        String title,
        String content,
        String imageUrl,
        AnnouncementType type,
        LocalDateTime publishedAt,
        LocalDateTime updatedAt
) {
}
