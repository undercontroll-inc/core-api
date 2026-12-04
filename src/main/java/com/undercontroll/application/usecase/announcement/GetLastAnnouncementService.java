package com.undercontroll.application.usecase.announcement;

import com.undercontroll.domain.repository.AnnouncementRepository;
import com.undercontroll.application.port.out.ObjectStorageGateway;
import com.undercontroll.application.dto.announcement.AnnouncementOutput;
import com.undercontroll.application.port.in.announcement.GetLastAnnouncementUseCase;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import java.util.Optional;

@Service
@RequiredArgsConstructor
public class GetLastAnnouncementService implements GetLastAnnouncementUseCase {

    private final AnnouncementRepository announcementGateway;
    private final ObjectStorageGateway storageGateway;

    @Override
    public Optional<AnnouncementOutput> execute() {
        return announcementGateway.findLastAnnouncement()
                .map(announcement -> AnnouncementOutputs.from(announcement, storageGateway));
    }
}
