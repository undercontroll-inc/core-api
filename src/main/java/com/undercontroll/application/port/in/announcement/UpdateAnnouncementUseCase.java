package com.undercontroll.application.port.in.announcement;

import com.undercontroll.domain.model.announcement.AnnouncementType;
import com.undercontroll.domain.storage.PresignedUploadUrl;
import java.time.LocalDateTime;
import com.undercontroll.application.dto.announcement.AnnouncementImageUpload;

public interface UpdateAnnouncementUseCase {

    Output execute(Integer announcementId, Input input);

    record Input(
            String title,
            String content,
            AnnouncementImageUpload imageUpload,
            Boolean removeImage,
            AnnouncementType type
    ) {
    }

    record Output(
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
}
