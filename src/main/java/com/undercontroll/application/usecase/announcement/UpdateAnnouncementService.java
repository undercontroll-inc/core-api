package com.undercontroll.application.usecase.announcement;

import com.undercontroll.application.dto.announcement.UpdateAnnouncementCommand;
import com.undercontroll.application.dto.announcement.UpdateAnnouncementResult;
import com.undercontroll.application.port.in.announcement.UpdateAnnouncementUseCase;
import com.undercontroll.application.port.out.ObjectStorageGateway;
import com.undercontroll.domain.exception.AnnouncementNotFoundException;
import com.undercontroll.domain.exception.InvalidAnnouncementException;
import com.undercontroll.domain.model.Announcement;
import com.undercontroll.domain.repository.AnnouncementRepository;
import com.undercontroll.domain.storage.PresignedUploadUrl;
import lombok.RequiredArgsConstructor;
import org.springframework.cache.annotation.CacheEvict;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class UpdateAnnouncementService implements UpdateAnnouncementUseCase {

    private final AnnouncementRepository announcementGateway;
    private final ObjectStorageGateway storageGateway;

    @Override
    @CacheEvict(value = {"announcements", "lastAnnouncement"}, allEntries = true)
    public UpdateAnnouncementResult execute(Integer announcementId, UpdateAnnouncementCommand input) {
        if (input.imageUpload() != null && Boolean.TRUE.equals(input.removeImage())) {
            throw new InvalidAnnouncementException("Cannot upload and remove an image at the same time");
        }

        Announcement announcement = announcementGateway
                .findById(announcementId)
                .orElseThrow(() -> new AnnouncementNotFoundException(
                        "Announcement with id " + announcementId + " not found"
                ));

        if (input.title() != null) {
            announcement.setTitle(input.title());
        }

        if (input.content() != null) {
            announcement.setContent(input.content());
        }

        if (Boolean.TRUE.equals(input.removeImage())) {
            announcement.setImageKey(null);
        }

        if (input.type() != null) {
            announcement.setType(input.type());
        }

        PresignedUploadUrl imageUpload = input.imageUpload() == null
                ? null
                : AnnouncementImages.presign(storageGateway, announcement.getId(), input.imageUpload());

        if (imageUpload != null) {
            announcement.setImageKey(imageUpload.key());
        }

        Announcement saved = announcementGateway.save(announcement);

        return new UpdateAnnouncementResult(
                saved.getId(),
                saved.getTitle(),
                saved.getContent(),
                AnnouncementOutputs.imageUrl(saved, storageGateway),
                imageUpload,
                saved.getType(),
                saved.getPublishedAt(),
                saved.getUpdatedAt()
        );
    }
}
