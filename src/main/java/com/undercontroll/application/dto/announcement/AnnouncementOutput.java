package com.undercontroll.application.dto.announcement;


import java.time.LocalDateTime;

public record AnnouncementOutput(
        Integer id,
        String title,
        String content,
        String imageUrl,
        AnnouncementType type,
        LocalDateTime publishedAt,
        LocalDateTime updatedAt
) {
}
