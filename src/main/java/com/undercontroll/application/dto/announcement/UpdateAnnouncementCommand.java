package com.undercontroll.application.dto.announcement;



public record UpdateAnnouncementCommand(
        String title,
        String content,
        AnnouncementImageUpload imageUpload,
        Boolean removeImage,
        AnnouncementType type
) {
}
