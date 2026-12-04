package com.undercontroll.application.dto.announcement;

public enum AnnouncementType {
    PROMOTIONS, HOLIDAY, WARNINGS, RECOMMENDATIONS, UPDATES;

    public static AnnouncementType fromDomain(com.undercontroll.domain.model.announcement.AnnouncementType type) {
        return type == null ? null : valueOf(type.name());
    }

    public static com.undercontroll.domain.model.announcement.AnnouncementType toDomain(AnnouncementType type) {
        return type == null ? null : com.undercontroll.domain.model.announcement.AnnouncementType.valueOf(type.name());
    }
}
