package com.undercontroll.application.port.in.announcement;

import com.undercontroll.application.dto.announcement.UpdateAnnouncementCommand;
import com.undercontroll.application.dto.announcement.UpdateAnnouncementResult;

public interface UpdateAnnouncementUseCase {

    UpdateAnnouncementResult execute(Integer announcementId, UpdateAnnouncementCommand input);

}
