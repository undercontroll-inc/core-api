package com.undercontroll.application.dto.announcement;



public record CreateAnnouncementCommand(String title, String description, AnnouncementImageUpload imageUpload, AnnouncementType type) {
}
