package com.undercontroll.domain.usecase.announcement.impl;

import com.undercontroll.domain.model.event.AnnouncementCreatedEvent;
import com.undercontroll.domain.repository.AnnouncementRepository;
import com.undercontroll.domain.gateway.MetricName;
import com.undercontroll.domain.gateway.MetricsGateway;
import com.undercontroll.domain.gateway.NotificationGateway;
import com.undercontroll.domain.gateway.ObjectStorageGateway;
import com.undercontroll.domain.model.Announcement;
import com.undercontroll.domain.storage.PresignedUploadUrl;
import com.undercontroll.domain.usecase.announcement.AnnouncementImages;
import com.undercontroll.domain.usecase.announcement.CreateAnnouncementPort;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.cache.annotation.CacheEvict;
import org.springframework.stereotype.Service;

@Slf4j
@Service
@RequiredArgsConstructor
public class CreateAnnouncementImpl implements CreateAnnouncementPort {

    private final AnnouncementRepository announcementGateway;
    private final NotificationGateway notificationGateway;
    private final MetricsGateway metricsGateway;
    private final ObjectStorageGateway storageGateway;

    @Override
    @CacheEvict(value = {"announcements", "lastAnnouncement"}, allEntries = true)
    public Output execute(Input input, String token) {
        if (input.imageUpload() != null) {
            AnnouncementImages.validate(input.imageUpload());
        }

        Announcement announcement = Announcement.builder()
                .title(input.title())
                .content(input.description())
                .type(input.type())
                .build();

        Announcement announcementCreated = announcementGateway.save(announcement);

        PresignedUploadUrl presignedUpload = input.imageUpload() == null
                ? null
                : AnnouncementImages.presign(storageGateway, announcementCreated.getId(), input.imageUpload());

        if (presignedUpload != null) {
            announcementCreated.setImageKey(presignedUpload.key());
            announcementCreated = announcementGateway.save(announcementCreated);
        }

        metricsGateway.increment(MetricName.ANNOUNCEMENT_CREATED);
        log.info("Announcement created id={} type={}", announcementCreated.getId(), announcementCreated.getType());

        notificationGateway.handleAnnouncementCreated(new AnnouncementCreatedEvent(announcementCreated, token));

        return new Output(
                announcementCreated.getId(),
                announcementCreated.getTitle(),
                announcementCreated.getContent(),
                presignedUpload,
                announcementCreated.getType(),
                announcementCreated.getPublishedAt(),
                announcementCreated.getUpdatedAt()
        );
    }
}
