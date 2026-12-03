package com.undercontroll.application.port.in.announcement;

import com.undercontroll.domain.model.announcement.AnnouncementType;
import java.util.List;
import com.undercontroll.application.dto.announcement.AnnouncementOutput;

public interface GetAnnouncementsUseCase {

    Output execute(Integer page, Integer size, AnnouncementType type);

    record Output(
            List<AnnouncementOutput> announcements,
            long totalElements,
            int totalPages,
            Integer page,
            Integer size
    ) {
    }
}
