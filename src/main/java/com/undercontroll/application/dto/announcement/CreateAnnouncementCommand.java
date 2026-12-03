package com.undercontroll.application.dto.announcement;

import com.undercontroll.domain.model.announcement.AnnouncementType;

public record CreateAnnouncementCommand(String title, String description, AnnouncementImageUpload imageUpload, AnnouncementType type) {
}
