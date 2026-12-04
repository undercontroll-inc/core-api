package com.undercontroll.application.port.in.announcement;

import java.util.Optional;
import com.undercontroll.application.dto.announcement.AnnouncementOutput;

public interface GetLastAnnouncementUseCase {
    Optional<AnnouncementOutput> execute();
}
