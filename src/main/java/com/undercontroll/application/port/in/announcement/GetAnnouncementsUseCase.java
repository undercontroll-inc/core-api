package com.undercontroll.application.port.in.announcement;

import com.undercontroll.application.dto.announcement.GetAnnouncementsResult;
import com.undercontroll.domain.model.announcement.AnnouncementType;

public interface GetAnnouncementsUseCase {

    GetAnnouncementsResult execute(Integer page, Integer size, AnnouncementType type);

}
