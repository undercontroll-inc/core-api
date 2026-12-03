package com.undercontroll.application.dto.announcement;

import com.undercontroll.domain.model.announcement.AnnouncementType;

public record UpdateAnnouncementCommand(
        String title,
        String content,
        AnnouncementImageUpload imageUpload,
        Boolean removeImage,
        AnnouncementType type
) {
}
