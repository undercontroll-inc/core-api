package com.undercontroll.application.dto.announcement;

import com.undercontroll.domain.model.announcement.AnnouncementType;
import com.undercontroll.domain.storage.PresignedUploadUrl;
import java.time.LocalDateTime;

public record UpdateAnnouncementResult(
        Integer id,
        String title,
        String content,
        String imageUrl,
        PresignedUploadUrl imageUpload,
        AnnouncementType type,
        LocalDateTime publishedAt,
        LocalDateTime updatedAt
) {
}
