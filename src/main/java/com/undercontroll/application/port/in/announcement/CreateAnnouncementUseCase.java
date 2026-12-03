package com.undercontroll.application.port.in.announcement;

import com.undercontroll.domain.model.announcement.AnnouncementType;
import com.undercontroll.domain.storage.PresignedUploadUrl;
import java.time.LocalDateTime;
import com.undercontroll.application.dto.announcement.AnnouncementImageUpload;

public interface CreateAnnouncementUseCase {

    Output execute(Input input, String token);

    record Input(String title, String description, AnnouncementImageUpload imageUpload, AnnouncementType type) {
    }

    record Output(
            Integer id,
            String title,
            String content,
            PresignedUploadUrl imageUpload,
            AnnouncementType type,
            LocalDateTime publishedAt,
            LocalDateTime updatedAt
    ) {
    }
}
