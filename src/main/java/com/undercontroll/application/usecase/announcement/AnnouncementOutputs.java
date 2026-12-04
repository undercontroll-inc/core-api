package com.undercontroll.application.usecase.announcement;

import com.undercontroll.application.dto.announcement.AnnouncementType;
import com.undercontroll.application.port.out.ObjectStorageGateway;
import com.undercontroll.domain.model.Announcement;
import com.undercontroll.application.dto.announcement.AnnouncementOutput;

public final class AnnouncementOutputs {

    private AnnouncementOutputs() {
    }

    public static String imageUrl(Announcement announcement, ObjectStorageGateway storageGateway) {
        return AnnouncementImages.readUrl(storageGateway, announcement);
    }

    public static AnnouncementOutput from(Announcement announcement, ObjectStorageGateway storageGateway) {
        return new AnnouncementOutput(
                announcement.getId(),
                announcement.getTitle(),
                announcement.getContent(),
                imageUrl(announcement, storageGateway),
                AnnouncementType.fromDomain(announcement.getType()),
                announcement.getPublishedAt(),
                announcement.getUpdatedAt()
        );
    }
}
