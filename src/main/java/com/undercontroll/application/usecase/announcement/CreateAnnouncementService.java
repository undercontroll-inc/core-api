package com.undercontroll.application.usecase.announcement;

import com.undercontroll.application.dto.announcement.CreateAnnouncementCommand;
import com.undercontroll.application.dto.announcement.CreateAnnouncementResult;
import com.undercontroll.application.port.in.announcement.CreateAnnouncementUseCase;
import com.undercontroll.application.port.out.MetricName;
import com.undercontroll.application.port.out.MetricsGateway;
import com.undercontroll.application.port.out.NotificationGateway;
import com.undercontroll.application.port.out.ObjectStorageGateway;
import com.undercontroll.domain.model.Announcement;
import com.undercontroll.domain.model.event.AnnouncementCreatedEvent;
import com.undercontroll.domain.repository.AnnouncementRepository;
import com.undercontroll.domain.storage.PresignedUploadUrl;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.cache.annotation.CacheEvict;
import org.springframework.stereotype.Service;

@Slf4j
@Service
@RequiredArgsConstructor
public class CreateAnnouncementService implements CreateAnnouncementUseCase {

    private final AnnouncementRepository announcementGateway;
    private final NotificationGateway notificationGateway;
    private final MetricsGateway metricsGateway;
    private final ObjectStorageGateway storageGateway;

    @Override
    @CacheEvict(value = {"announcements", "lastAnnouncement"}, allEntries = true)
    public CreateAnnouncementResult execute(CreateAnnouncementCommand input, String token) {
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

        return new CreateAnnouncementResult(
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
