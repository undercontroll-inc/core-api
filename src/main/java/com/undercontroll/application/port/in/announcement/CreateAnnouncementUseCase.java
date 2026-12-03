package com.undercontroll.application.port.in.announcement;

import com.undercontroll.application.dto.announcement.CreateAnnouncementCommand;
import com.undercontroll.application.dto.announcement.CreateAnnouncementResult;

public interface CreateAnnouncementUseCase {

    CreateAnnouncementResult execute(CreateAnnouncementCommand input, String token);

}
